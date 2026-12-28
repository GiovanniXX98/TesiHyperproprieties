module Parser
  ( parseProgramFile
  ) where

import AST
import Data.Char (isAlpha, isAlphaNum, isDigit, isSpace)
import Data.List (isPrefixOf)
import qualified Data.Map.Strict as M

type Line = (Int, String)  -- (indent, trimmed content)
type FuncEnv = M.Map String ([String], Stmt)

-- | Parse a Python/mini-lang program file into (paramNames, Stmt).
-- Supports multiple `def`s, `class` methods, `if __name__ == "__main__":` skipping,
-- lists, dicts, indexing, `len(...)`, `.append(...)`, `break`/`continue`.
parseProgramFile :: String -> ([String], Stmt)
parseProgramFile src =
  let ls = preprocessLines (lines src)
      (funcs, topStmt) = parseTopLevel ls
      entry = case M.lookup "run" funcs of
        Just r  -> Just r
        Nothing -> case M.lookup "main" funcs of
          Just m  -> Just m
          Nothing -> case M.toList funcs of
            ((_, f):_) -> Just f
            []         -> Nothing
  in case entry of
       Just (params, body) -> (params, inlineCalls funcs body)
       Nothing             -> (["x"], inlineCalls funcs topStmt)

preprocessLines :: [String] -> [Line]
preprocessLines = go False
  where
    go _ [] = []
    go inDoc (l:ls) =
      let trimmed = dropWhile isSpace l
          indent  = length l - length trimmed
      in if inDoc
           then if "\"\"\"" `isPrefixOf` trimmed || "'''" `isPrefixOf` trimmed
                  then go False ls
                  else go True ls
           else if null trimmed || "#" `isPrefixOf` trimmed
                  then go False ls
                  else if "\"\"\"" `isPrefixOf` trimmed || "'''" `isPrefixOf` trimmed
                         then let rest = drop 3 trimmed
                              in if "\"\"\"" `isPrefixOf` rest || "'''" `isPrefixOf` rest || ("\"\"\"" `isInfixOfStr` rest)
                                   then go False ls
                                   else go True ls
                         else (indent, stripComment trimmed) : go False ls

isInfixOfStr :: String -> String -> Bool
isInfixOfStr needle haystack
  | null needle = True
  | otherwise = case haystack of
      []     -> False
      (_:hs) -> needle `isPrefixOf` haystack || isInfixOfStr needle hs

stripComment :: String -> String
stripComment = reverse . dropWhile isSpace . reverse . takeWhile (/= '#')

-- | Parse top-level `def`, `class`, and skip `if __name__ == "__main__":`.
parseTopLevel :: [Line] -> (FuncEnv, Stmt)
parseTopLevel = go M.empty Skip
  where
    go funcs acc [] = (funcs, acc)
    go funcs acc cur@((ind, s):rest)
      | isMainGuard s =
          go funcs acc (dropBlock ind rest)
      | "def " `isPrefixOf` s =
          let (name, params) = parseDefHeader s
              (body, _) = parseBlock (takeBlock ind rest)
              after = dropBlock ind rest
          in go (M.insert name (params, body) funcs) acc after
      | "class " `isPrefixOf` s =
          let classBody = takeBlock ind rest
              (cFuncs, _) = parseTopLevel classBody
              after = dropBlock ind rest
          in go (M.union cFuncs funcs) acc after
      | otherwise =
          let (st, rest') = parseStmt cur
              acc' = case acc of { Skip -> st; _ -> Seq acc st }
          in go funcs acc' rest'

isMainGuard :: String -> Bool
isMainGuard s =
  "if " `isPrefixOf` s && "__name__" `isInfixOfStr` s && "__main__" `isInfixOfStr` s

parseDefHeader :: String -> (String, [String])
parseDefHeader s =
  let afterDef = drop 4 s
      name = takeWhile (\c -> isAlphaNum c || c == '_') afterDef
      inside = takeWhile (/= ')') (drop 1 (dropWhile (/= '(') afterDef))
      rawParams = splitComma inside
      params = [ takeWhile (\c -> isAlphaNum c || c == '_') (dropWhile isSpace p)
               | p <- rawParams, not (null (dropWhile isSpace p)) ]
  in (name, if null params then ["x"] else params)

splitComma :: String -> [String]
splitComma "" = []
splitComma s =
  let (a, b) = break (== ',') s
  in a : case b of
           []     -> []
           (_:bs) -> splitComma bs

-- | Inline helper function calls `Call name args` into `Stmt`.
inlineCalls :: FuncEnv -> Stmt -> Stmt
inlineCalls funcs stmt = case stmt of
  Assign v (Call fname args) ->
    case M.lookup fname funcs of
      Just (params, body) ->
        let argAssigns = foldr Seq Skip [Assign p a | (p, a) <- zip params args]
            inlinedBody = inlineCalls funcs body
        in Seq argAssigns (replaceOutVar v inlinedBody)
      Nothing -> Assign v (Call fname args)
  Seq s1 s2   -> Seq (inlineCalls funcs s1) (inlineCalls funcs s2)
  If c s1 s2  -> If c (inlineCalls funcs s1) (inlineCalls funcs s2)
  While c b   -> While c (inlineCalls funcs b)
  For v a b s -> For v a b (inlineCalls funcs s)
  other       -> other

replaceOutVar :: String -> Stmt -> Stmt
replaceOutVar target stmt = case stmt of
  Assign "out" e -> Assign target e
  Seq s1 s2      -> Seq (replaceOutVar target s1) (replaceOutVar target s2)
  If c s1 s2     -> If c (replaceOutVar target s1) (replaceOutVar target s2)
  While c b      -> While c (replaceOutVar target b)
  other          -> other

parseBlock :: [Line] -> (Stmt, [Line])
parseBlock [] = (Skip, [])
parseBlock ls@((baseIndent, _):_) = go ls
  where
    go [] = (Skip, [])
    go cur@((ind, _):_)
      | ind < baseIndent = (Skip, cur)
      | otherwise =
          let (s1, rest1) = parseStmt cur
              (s2, rest2) = go rest1
          in case (s1, s2) of
               (Skip, _) -> (s2, rest2)
               (_, Skip) -> (s1, rest2)
               _         -> (Seq s1 s2, rest2)

parseStmt :: [Line] -> (Stmt, [Line])
parseStmt [] = (Skip, [])
parseStmt ((ind, s):rest)
  | isMainGuard s = (Skip, dropBlock ind rest)
  | s == "break" || "break " `isPrefixOf` s = (Break, rest)
  | s == "continue" || "continue " `isPrefixOf` s = (Continue, rest)
  | s == "pass" = (Skip, rest)
  | "while " `isPrefixOf` s =
      let condStr = dropTrailingColon (drop 6 s)
          (body, _) = parseBlock (takeBlock ind rest)
          after = dropBlock ind rest
      in (While (parseExpr condStr) body, after)
  | "if " `isPrefixOf` s =
      let condStr = dropTrailingColon (drop 3 s)
          (thenB, _) = parseBlock (takeBlock ind rest)
          afterThen = dropBlock ind rest
      in case afterThen of
           ((ind2, s2):rest2) | ind2 == ind && "else:" `isPrefixOf` s2 ->
             let (elseB, _) = parseBlock (takeBlock ind rest2)
                 afterElse = dropBlock ind rest2
             in (If (parseExpr condStr) thenB elseB, afterElse)
           _ -> (If (parseExpr condStr) thenB Skip, afterThen)
  | "return " `isPrefixOf` s =
      (Assign "out" (parseExpr (drop 7 s)), rest)
  | "for " `isPrefixOf` s =
      let afterFor = drop 4 s
          var = takeWhile (\c -> isAlphaNum c || c == '_') afterFor
          inRange = dropWhile (/= '(') afterFor
          argsStr = takeWhile (/= ')') (drop 1 inRange)
          args = map (dropWhile isSpace) (splitComma argsStr)
          (startE, endE) = case args of
            [e]    -> (LitInt 0, parseExpr e)
            [a, b] -> (parseExpr a, parseExpr b)
            _      -> (LitInt 0, LitInt 0)
          (body, _) = parseBlock (takeBlock ind rest)
          after = dropBlock ind rest
      in (For var startE endE body, after)
  | ".append(" `isInfixOfStr` s =
      let (obj, rhs) = splitOp ".append(" s
          argStr = reverse (drop 1 (dropWhile isSpace (reverse rhs)))
      in (Append (trim obj) (parseExpr argStr), rest)
  | otherwise =
      (parseAssign s, rest)

takeBlock :: Int -> [Line] -> [Line]
takeBlock baseInd = takeWhile (\(i, _) -> i > baseInd)

dropBlock :: Int -> [Line] -> [Line]
dropBlock baseInd = dropWhile (\(i, _) -> i > baseInd)

dropTrailingColon :: String -> String
dropTrailingColon s =
  let r = dropWhile isSpace (reverse s)
  in case r of
       (':':rs) -> reverse (dropWhile isSpace rs)
       _        -> s

parseAssign :: String -> Stmt
parseAssign s
  | "+=" `isInfixOfStr` s =
      let (lhs, rhs) = splitOp "+=" s
          lhs' = normalizeLhs (trim lhs)
      in Assign lhs' (BinOp Add (Var lhs') (parseExpr rhs))
  | "-=" `isInfixOfStr` s =
      let (lhs, rhs) = splitOp "-=" s
          lhs' = normalizeLhs (trim lhs)
      in Assign lhs' (BinOp Sub (Var lhs') (parseExpr rhs))
  | "=" `isInfixOfStr` s =
      let (lhs, rhs) = splitOp "=" s
          lhs' = trim lhs
          rhs' = trim rhs
      in if "[" `isInfixOfStr` lhs' && "]" `isInfixOfStr` lhs'
           then let (arr, idxPart) = splitOp "[" lhs'
                    idxStr = takeWhile (/= ']') idxPart
                in IndexAssign (trim arr) (parseExpr idxStr) (parseExpr rhs')
           else if " if " `isInfixOfStr` rhs' && " else " `isInfixOfStr` rhs'
                  then let (thenPart, rest1) = splitOp " if " rhs'
                           (condPart, elsePart) = splitOp " else " rest1
                       in If (parseExpr condPart)
                             (Assign (normalizeLhs lhs') (parseExpr thenPart))
                             (Assign (normalizeLhs lhs') (parseExpr elsePart))
                  else Assign (normalizeLhs lhs') (parseExpr rhs')
  | otherwise = Skip

normalizeLhs :: String -> String
normalizeLhs s
  | "." `isInfixOfStr` s = map (\c -> if c == '.' then '_' else c) s
  | otherwise            = s

splitOp :: String -> String -> (String, String)
splitOp op str = go "" str
  where
    go acc [] = (reverse acc, "")
    go acc rest@(c:cs)
      | op `isPrefixOf` rest = (reverse acc, drop (length op) rest)
      | otherwise = go (c:acc) cs

trim :: String -> String
trim = reverse . dropWhile isSpace . reverse . dropWhile isSpace

-- Recursive-descent expression parser
data Tok
  = TInt Integer | TIdent String | TOp String
  | TLParen | TRParen | TLBracket | TRBracket | TLBrace | TRBrace
  | TComma | TColon | TDot
  deriving (Show, Eq)

tokenize :: String -> [Tok]
tokenize [] = []
tokenize (c:cs)
  | isSpace c = tokenize cs
  | c == '('  = TLParen : tokenize cs
  | c == ')'  = TRParen : tokenize cs
  | c == '['  = TLBracket : tokenize cs
  | c == ']'  = TRBracket : tokenize cs
  | c == '{'  = TLBrace : tokenize cs
  | c == '}'  = TRBrace : tokenize cs
  | c == ','  = TComma : tokenize cs
  | c == ':'  = TColon : tokenize cs
  | c == '.'  = TDot : tokenize cs
  | isDigit c =
      let (ds, rest) = span isDigit (c:cs)
      in TInt (read ds) : tokenize rest
  | isAlpha c || c == '_' =
      let (idStr, rest) = span (\x -> isAlphaNum x || x == '_') (c:cs)
      in TIdent idStr : tokenize rest
  | (c2:rest) <- cs, [c, c2] `elem` ["==", "!=", "<=", ">=", "//"] =
      TOp [c, c2] : tokenize rest
  | c `elem` "+-*/%<>" = TOp [c] : tokenize cs
  | otherwise = tokenize cs

parseExpr :: String -> Expr
parseExpr s = fst (parseOr (tokenize s))

parseOr :: [Tok] -> (Expr, [Tok])
parseOr toks =
  let (e1, rest) = parseAnd toks
  in case rest of
       (TIdent "or" : r) -> let (e2, r2) = parseOr r in (BinOp Or e1 e2, r2)
       _                 -> (e1, rest)

parseAnd :: [Tok] -> (Expr, [Tok])
parseAnd toks =
  let (e1, rest) = parseCmp toks
  in case rest of
       (TIdent "and" : r) -> let (e2, r2) = parseAnd r in (BinOp And e1 e2, r2)
       _                  -> (e1, rest)

parseCmp :: [Tok] -> (Expr, [Tok])
parseCmp toks =
  let (e1, rest) = parseAdd toks
  in case rest of
       (TOp "==" : r) -> let (e2, r2) = parseAdd r in (BinOp Eq e1 e2, r2)
       (TOp "!=" : r) -> let (e2, r2) = parseAdd r in (BinOp Neq e1 e2, r2)
       (TOp "<"  : r) -> let (e2, r2) = parseAdd r in (BinOp Lt e1 e2, r2)
       (TOp "<=" : r) -> let (e2, r2) = parseAdd r in (BinOp Le e1 e2, r2)
       (TOp ">"  : r) -> let (e2, r2) = parseAdd r in (BinOp Gt e1 e2, r2)
       (TOp ">=" : r) -> let (e2, r2) = parseAdd r in (BinOp Ge e1 e2, r2)
       _              -> (e1, rest)

parseAdd :: [Tok] -> (Expr, [Tok])
parseAdd toks =
  let (e1, rest) = parseMul toks
  in go e1 rest
  where
    go acc (TOp "+" : r) = let (e2, r2) = parseMul r in go (BinOp Add acc e2) r2
    go acc (TOp "-" : r) = let (e2, r2) = parseMul r in go (BinOp Sub acc e2) r2
    go acc r             = (acc, r)

parseMul :: [Tok] -> (Expr, [Tok])
parseMul toks =
  let (e1, rest) = parseUnary toks
  in go e1 rest
  where
    go acc (TOp "*"  : r) = let (e2, r2) = parseUnary r in go (BinOp Mul acc e2) r2
    go acc (TOp "/"  : r) = let (e2, r2) = parseUnary r in go (BinOp Div acc e2) r2
    go acc (TOp "//" : r) = let (e2, r2) = parseUnary r in go (BinOp Div acc e2) r2
    go acc (TOp "%"  : r) = let (e2, r2) = parseUnary r in go (BinOp Mod acc e2) r2
    go acc r              = (acc, r)

parseUnary :: [Tok] -> (Expr, [Tok])
parseUnary (TOp "-" : r)      = let (e, r2) = parseUnary r in (UnOp Neg e, r2)
parseUnary (TIdent "not" : r) = let (e, r2) = parseUnary r in (UnOp Not e, r2)
parseUnary (TIdent "abs" : TLParen : r) =
  let (e, r2) = parseOr r
  in case r2 of
       (TRParen : r3) -> (UnOp Abs e, r3)
       _              -> (UnOp Abs e, r2)
parseUnary (TIdent "len" : TLParen : r) =
  let (e, r2) = parseOr r
  in case r2 of
       (TRParen : r3) -> (Len e, r3)
       _              -> (Len e, r2)
parseUnary toks = parsePostfix toks

parsePostfix :: [Tok] -> (Expr, [Tok])
parsePostfix toks =
  let (base, rest) = parseAtom toks
  in go base rest
  where
    go acc (TLBracket : r) =
      let (idx, r2) = parseOr r
      in case r2 of
           (TRBracket : r3) -> go (Index acc idx) r3
           _                -> go (Index acc idx) r2
    go acc (TDot : TIdent fld : r) =
      case r of
        (TLParen : r2) ->
          let (args, r3) = parseArgList r2
          in go (Call fld (acc : args)) r3
        _ -> go (FieldAccess acc fld) r
    go acc r = (acc, r)

parseAtom :: [Tok] -> (Expr, [Tok])
parseAtom (TInt n : r)          = (LitInt n, r)
parseAtom (TIdent "True" : r)   = (LitBool True, r)
parseAtom (TIdent "False" : r)  = (LitBool False, r)
parseAtom (TIdent fn : TLParen : r) =
  let (args, r2) = parseArgList r
  in (Call fn args, r2)
parseAtom (TIdent v : r)        = (Var v, r)
parseAtom (TLBracket : r)       = parseListLit r
parseAtom (TLBrace : r)         = parseDictLit r
parseAtom (TLParen : r)         =
  let (e, r2) = parseOr r
  in case r2 of
       (TRParen : r3) -> (e, r3)
       _              -> (e, r2)
parseAtom r = (LitInt 0, r)

parseArgList :: [Tok] -> ([Expr], [Tok])
parseArgList (TRParen : r) = ([], r)
parseArgList toks =
  let (e, r) = parseOr toks
  in case r of
       (TComma : r2)  -> let (es, r3) = parseArgList r2 in (e : es, r3)
       (TRParen : r2) -> ([e], r2)
       _              -> ([e], r)

parseListLit :: [Tok] -> (Expr, [Tok])
parseListLit (TRBracket : r) = (ListLit [], r)
parseListLit toks =
  let (e, r) = parseOr toks
  in case r of
       (TComma : r2) -> case parseListLit r2 of
         (ListLit es, r3) -> (ListLit (e : es), r3)
         (_, r3)          -> (ListLit [e], r3)
       (TRBracket : r2) -> (ListLit [e], r2)
       _                -> (ListLit [e], r)

parseDictLit :: [Tok] -> (Expr, [Tok])
parseDictLit (TRBrace : r) = (DictLit [], r)
parseDictLit toks =
  let (k, r1) = parseOr toks
      r2 = case r1 of { (TColon : rest) -> rest; _ -> r1 }
      (v, r3) = parseOr r2
  in case r3 of
       (TComma : r4) -> case parseDictLit r4 of
         (DictLit kvs, r5) -> (DictLit ((k, v) : kvs), r5)
         (_, r5)           -> (DictLit [(k, v)], r5)
       (TRBrace : r4) -> (DictLit [(k, v)], r4)
       _              -> (DictLit [(k, v)], r3)
