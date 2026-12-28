module SmtLib
  ( generateSmtLib2
  , generateInductionSmtLib2
  , isZ3Available
  , verifyWithZ3
  ) where

import AST
import Control.Exception (IOException, try)
import Data.List (intercalate, nub)
import qualified Data.Map.Strict as M
import System.Exit (ExitCode(..))
import System.Process (readProcessWithExitCode)

-- | Check if z3 is available on PATH.
isZ3Available :: IO Bool
isZ3Available = do
  res <- try (readProcessWithExitCode "z3" ["--version"] "") :: IO (Either IOException (ExitCode, String, String))
  case res of
    Right (ExitSuccess, _, _) -> return True
    _                         -> return False

-- | Symbolic environment mapping variable name -> SMT-LIB2 term string
type SmtEnv = M.Map String String

-- | Collect all variable names mentioned in a statement or RelExpr
collectVarsStmt :: Stmt -> [String]
collectVarsStmt s = case s of
  Skip              -> []
  Assign v e        -> v : collectVarsExpr e
  Append v e        -> v : collectVarsExpr e
  IndexAssign v k e -> v : collectVarsExpr k ++ collectVarsExpr e
  Break             -> []
  Continue          -> []
  Seq s1 s2         -> collectVarsStmt s1 ++ collectVarsStmt s2
  If c s1 s2        -> collectVarsExpr c ++ collectVarsStmt s1 ++ collectVarsStmt s2
  While c b         -> collectVarsExpr c ++ collectVarsStmt b
  For v a b s1      -> v : collectVarsExpr a ++ collectVarsExpr b ++ collectVarsStmt s1
  BoundExceeded     -> []

collectVarsExpr :: Expr -> [String]
collectVarsExpr e = case e of
  Var v          -> [v]
  LitInt _       -> []
  LitBool _      -> []
  BinOp _ e1 e2  -> collectVarsExpr e1 ++ collectVarsExpr e2
  UnOp _ e1      -> collectVarsExpr e1
  ListLit es     -> concatMap collectVarsExpr es
  DictLit kvs    -> concatMap (\(k, v) -> collectVarsExpr k ++ collectVarsExpr v) kvs
  Index a i      -> collectVarsExpr a ++ collectVarsExpr i
  Len a          -> collectVarsExpr a
  FieldAccess o _ -> collectVarsExpr o
  Call _ args    -> concatMap collectVarsExpr args

collectVarsRel :: RelExpr -> [String]
collectVarsRel r = case r of
  RelVar _ v       -> [v]
  RelLitInt _      -> []
  RelLitBool _     -> []
  RelBinOp _ r1 r2 -> collectVarsRel r1 ++ collectVarsRel r2
  RelUnOp _ r1     -> collectVarsRel r1

exprToSmt :: SmtEnv -> Expr -> String
exprToSmt env e = case e of
  Var v -> M.findWithDefault v v env
  LitInt n -> if n < 0 then "(- " ++ show (abs n) ++ ")" else show n
  LitBool b -> if b then "true" else "false"
  UnOp Neg e1 -> "(- " ++ exprToSmt env e1 ++ ")"
  UnOp Not e1 -> "(not " ++ exprToSmt env e1 ++ ")"
  UnOp Abs e1 -> "(abs " ++ exprToSmt env e1 ++ ")"
  ListLit es -> show (length es)
  DictLit kvs -> show (length kvs)
  Index _ _ -> "0"
  Len (ListLit es) -> show (length es)
  Len (DictLit kvs) -> show (length kvs)
  Len _ -> "0"
  FieldAccess (Var o) f -> M.findWithDefault (o ++ "_" ++ f) (o ++ "_" ++ f) env
  FieldAccess _ _ -> "0"
  Call _ _ -> "0"
  BinOp op e1 e2 ->
    let s1 = exprToSmt env e1
        s2 = exprToSmt env e2
        opStr = case op of
          Add -> "+"
          Sub -> "-"
          Mul -> "*"
          Div -> "div"
          Mod -> "mod"
          Eq  -> "="
          Neq -> "distinct"
          Lt  -> "<"
          Le  -> "<="
          Gt  -> ">"
          Ge  -> ">="
          And -> "and"
          Or  -> "or"
    in "(" ++ opStr ++ " " ++ s1 ++ " " ++ s2 ++ ")"

-- | Symbolically execute an unrolled statement into an SMT-LIB2 environment
-- and a boolean term representing whether BoundExceeded was reached.
stmtToSmt :: SmtEnv -> Stmt -> (SmtEnv, String)
stmtToSmt env stmt = case stmt of
  Skip -> (env, "false")
  Break -> (env, "false")
  Continue -> (env, "false")
  Append _ _ -> (env, "false")
  IndexAssign {} -> (env, "false")
  BoundExceeded -> (env, "true")
  Assign v e ->
    let val = exprToSmt env e
    in (M.insert v val env, "false")
  Seq s1 s2 ->
    let (env1, b1) = stmtToSmt env s1
        (env2, b2) = stmtToSmt env1 s2
    in (env2, "(or " ++ b1 ++ " " ++ b2 ++ ")")
  If c s1 s2 ->
    let condSmt = exprToSmt env c
        (env1, b1) = stmtToSmt env s1
        (env2, b2) = stmtToSmt env s2
        allKeys = nub (M.keys env1 ++ M.keys env2)
        merged = M.fromList
          [ (k, "(ite " ++ condSmt ++ " "
                  ++ M.findWithDefault (M.findWithDefault k k env) k env1 ++ " "
                  ++ M.findWithDefault (M.findWithDefault k k env) k env2 ++ ")")
          | k <- allKeys
          ]
        bMerged = "(ite " ++ condSmt ++ " " ++ b1 ++ " " ++ b2 ++ ")"
    in (merged, bMerged)
  While _ _ -> (env, "true")
  For {}    -> (env, "true")

relExprToSmt :: [SmtEnv] -> RelExpr -> String
relExprToSmt envs r = case r of
  RelVar idx v ->
    let env = envs !! idx
    in M.findWithDefault (v ++ "_r" ++ show idx) v env
  RelLitInt n -> if n < 0 then "(- " ++ show (abs n) ++ ")" else show n
  RelLitBool b -> if b then "true" else "false"
  RelUnOp Neg r1 -> "(- " ++ relExprToSmt envs r1 ++ ")"
  RelUnOp Not r1 -> "(not " ++ relExprToSmt envs r1 ++ ")"
  RelUnOp Abs r1 -> "(abs " ++ relExprToSmt envs r1 ++ ")"
  RelBinOp op r1 r2 ->
    let s1 = relExprToSmt envs r1
        s2 = relExprToSmt envs r2
        opStr = case op of
          Add -> "+"
          Sub -> "-"
          Mul -> "*"
          Div -> "div"
          Mod -> "mod"
          Eq  -> "="
          Neq -> "distinct"
          Lt  -> "<"
          Le  -> "<="
          Gt  -> ">"
          Ge  -> ">="
          And -> "and"
          Or  -> "or"
    in "(" ++ opStr ++ " " ++ s1 ++ " " ++ s2 ++ ")"

-- | Generate SMT-LIB2 script for k-safety verification of an unrolled statement.
generateSmtLib2 :: Stmt -> KProperty -> String
generateSmtLib2 unrolled prop =
  let k = propK prop
      allVars = nub (collectVarsStmt unrolled ++ collectVarsRel (propPre prop) ++ collectVarsRel (propPost prop))
      initEnvs = [ M.fromList [(v, v ++ "_r" ++ show i) | v <- allVars] | i <- [0 .. k - 1] ]
      decls = [ "(declare-const " ++ v ++ "_r" ++ show i ++ " Int)"
              | i <- [0 .. k - 1], v <- allVars ]
      results = map (`stmtToSmt` unrolled) initEnvs
      finalEnvs = map fst results
      boundFlags = map snd results
      preSmt = relExprToSmt initEnvs (propPre prop)
      postSmt = relExprToSmt finalEnvs (propPost prop)
      anyBound = "(or " ++ unwords boundFlags ++ ")"
  in unlines $
       [ "; Descartes-GA k-safety SMT-LIB2 encoding for: " ++ propName prop
       , "(set-logic ALL)"
       ] ++ decls ++
       [ "(assert " ++ preSmt ++ ")"
       , "; Check if bound exceeded or postcondition violated"
       , "(assert (or " ++ anyBound ++ " (not " ++ postSmt ++ ")))"
       , "(check-sat)"
       , "(get-model)"
       ]

-- | Run z3 on the generated SMT-LIB2 script.
verifyWithZ3 :: Stmt -> KProperty -> IO VerifierResult
verifyWithZ3 unrolled prop = do
  let smt = generateSmtLib2 unrolled prop
  (code, out, err) <- readProcessWithExitCode "z3" ["-in"] smt
  case code of
    ExitSuccess ->
      let ls = lines out
      in case ls of
           ("unsat":_) -> return (Verified (propName prop))
           ("sat":rest) -> return (Violated (propName prop) (intercalate " " rest))
           _           -> return (BypassToFuzzer ("Z3 returned unknown/unexpected: " ++ out))
    ExitFailure _ ->
      return (BypassToFuzzer ("Z3 failed: " ++ err))

-- | Generate SMT-LIB2 for universal k-induction (base case n=0 and inductive step n -> n+1).
generateInductionSmtLib2 :: Stmt -> Expr -> Stmt -> KProperty -> String
generateInductionSmtLib2 prefix cond body prop =
  let k = propK prop
      allVars = nub (collectVarsStmt prefix ++ collectVarsExpr cond ++ collectVarsStmt body
                     ++ collectVarsRel (propPre prop) ++ collectVarsRel (propPost prop))
      initEnvs = [ M.fromList [(v, v ++ "_r" ++ show i) | v <- allVars] | i <- [0 .. k - 1] ]
      decls = [ "(declare-const " ++ v ++ "_r" ++ show i ++ " Int)"
              | i <- [0 .. k - 1], v <- allVars ]
      -- Base case (n=0): after prefix, propPre ==> propPost
      baseEnvs = map (fst . (`stmtToSmt` prefix)) initEnvs
      preSmt = relExprToSmt initEnvs (propPre prop)
      basePostSmt = relExprToSmt baseEnvs (propPost prop)
      -- Inductive step (n -> n+1): propPost(s_n) ==> propPost(step(s_n))
      stepOne env =
        let cSmt = exprToSmt env cond
            (bodyEnv, _) = stmtToSmt env body
            allK = nub (M.keys env ++ M.keys bodyEnv)
        in M.fromList
             [ (v, "(ite " ++ cSmt ++ " "
                     ++ M.findWithDefault (M.findWithDefault v v env) v bodyEnv ++ " "
                     ++ M.findWithDefault v v env ++ ")")
             | v <- allK ]
      stepEnvs = map stepOne initEnvs
      indPreSmt = relExprToSmt initEnvs (propPost prop)
      indPostSmt = relExprToSmt stepEnvs (propPost prop)
  in unlines $
       [ "; Descartes-GA k-induction (base n=0 & step n->n+1) for: " ++ propName prop
       , "(set-logic ALL)"
       ] ++ decls ++
       [ "; Base case (n=0)"
       , "(push)"
       , "(assert " ++ preSmt ++ ")"
       , "(assert (not " ++ basePostSmt ++ "))"
       , "(check-sat)"
       , "(pop)"
       , "; Inductive step (n -> n+1)"
       , "(push)"
       , "(assert " ++ indPreSmt ++ ")"
       , "(assert (not " ++ indPostSmt ++ "))"
       , "(check-sat)"
       , "(pop)"
       ]
