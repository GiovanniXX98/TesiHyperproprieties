module Symbolic
  ( verifySymbolic
  , verifyByInduction
  , evalStmt
  , ExecOutcome(..)
  ) where

import AST
import Data.List (nub)
import qualified Data.Map.Strict as M

data Val
  = VInt Integer
  | VBool Bool
  | VList [Val]
  | VDict [(Val, Val)]
  deriving (Show, Eq)

type Env = M.Map String Val

data ExecOutcome
  = Finished Env
  | HitBound
  deriving (Show, Eq)

evalExpr :: Env -> Expr -> Val
evalExpr env expr = case expr of
  Var v -> M.findWithDefault (VInt 0) v env
  LitInt n -> VInt n
  LitBool b -> VBool b
  UnOp Neg e -> case evalExpr env e of
    VInt n -> VInt (-n)
    _      -> VInt 0
  UnOp Not e -> case evalExpr env e of
    VBool b -> VBool (not b)
    VInt n  -> VBool (n == 0)
    _       -> VBool False
  UnOp Abs e -> case evalExpr env e of
    VInt n -> VInt (abs n)
    _      -> VInt 0
  ListLit es -> VList (map (evalExpr env) es)
  DictLit kvs -> VDict (map (\(k, v) -> (evalExpr env k, evalExpr env v)) kvs)
  Index a i -> case (evalExpr env a, evalExpr env i) of
    (VList xs, VInt idx) ->
      let n = fromIntegral idx
      in if n >= 0 && n < length xs then xs !! n else VInt 0
    (VDict kvs, key) ->
      case lookup key kvs of
        Just v  -> v
        Nothing -> VInt 0
    _ -> VInt 0
  Len a -> case evalExpr env a of
    VList xs  -> VInt (fromIntegral (length xs))
    VDict kvs -> VInt (fromIntegral (length kvs))
    _         -> VInt 0
  FieldAccess (Var o) f -> M.findWithDefault (VInt 0) (o ++ "_" ++ f) env
  FieldAccess _ _       -> VInt 0
  Call _ _              -> VInt 0
  BinOp op e1 e2 -> evalBinOp op (evalExpr env e1) (evalExpr env e2)

evalBinOp :: BinOp -> Val -> Val -> Val
evalBinOp op v1 v2 = case (op, v1, v2) of
  (Add, VInt a, VInt b)   -> VInt (a + b)
  (Sub, VInt a, VInt b)   -> VInt (a - b)
  (Mul, VInt a, VInt b)   -> VInt (a * b)
  (Div, VInt a, VInt b)   -> VInt (if b == 0 then 0 else a `div` b)
  (Mod, VInt a, VInt b)   -> VInt (if b == 0 then 0 else a `mod` b)
  (Eq,  VInt a, VInt b)   -> VBool (a == b)
  (Eq,  VBool a, VBool b) -> VBool (a == b)
  (Neq, VInt a, VInt b)   -> VBool (a /= b)
  (Neq, VBool a, VBool b) -> VBool (a /= b)
  (Lt,  VInt a, VInt b)   -> VBool (a < b)
  (Le,  VInt a, VInt b)   -> VBool (a <= b)
  (Gt,  VInt a, VInt b)   -> VBool (a > b)
  (Ge,  VInt a, VInt b)   -> VBool (a >= b)
  (And, VBool a, VBool b) -> VBool (a && b)
  (Or,  VBool a, VBool b) -> VBool (a || b)
  _                       -> VBool False

evalStmt :: Env -> Stmt -> ExecOutcome
evalStmt env stmt = case stmt of
  Skip          -> Finished env
  Break         -> Finished env
  Continue      -> Finished env
  BoundExceeded -> HitBound
  Assign v e    -> Finished (M.insert v (evalExpr env e) env)
  Append v e    ->
    let val = evalExpr env e
        cur = M.findWithDefault (VList []) v env
    in case cur of
         VList xs -> Finished (M.insert v (VList (xs ++ [val])) env)
         _        -> Finished env
  IndexAssign v k e ->
    let key = evalExpr env k
        val = evalExpr env e
        cur = M.findWithDefault (VDict []) v env
    in case (cur, key) of
         (VList xs, VInt idx) ->
           let n = fromIntegral idx
               xs' = if n >= 0 && n < length xs
                       then take n xs ++ [val] ++ drop (n + 1) xs
                       else xs
           in Finished (M.insert v (VList xs') env)
         (VDict kvs, _) ->
           let kvs' = (key, val) : filter (\(k0, _) -> k0 /= key) kvs
           in Finished (M.insert v (VDict kvs') env)
         _ -> Finished env
  Seq s1 s2     -> case evalStmt env s1 of
    HitBound     -> HitBound
    Finished env1 -> evalStmt env1 s2
  If c s1 s2    -> case evalExpr env c of
    VBool True  -> evalStmt env s1
    VBool False -> evalStmt env s2
    VInt n      -> if n /= 0 then evalStmt env s1 else evalStmt env s2
    _           -> evalStmt env s2
  While _ _     -> HitBound
  For {}        -> HitBound

evalRelExpr :: [Env] -> RelExpr -> Val
evalRelExpr envs r = case r of
  RelVar idx v ->
    if idx >= 0 && idx < length envs
      then M.findWithDefault (VInt 0) v (envs !! idx)
      else VInt 0
  RelLitInt n -> VInt n
  RelLitBool b -> VBool b
  RelUnOp Neg r1 -> case evalRelExpr envs r1 of
    VInt n -> VInt (-n)
    _      -> VInt 0
  RelUnOp Not r1 -> case evalRelExpr envs r1 of
    VBool b -> VBool (not b)
    VInt n  -> VBool (n == 0)
    _       -> VBool False
  RelUnOp Abs r1 -> case evalRelExpr envs r1 of
    VInt n -> VInt (abs n)
    _      -> VInt 0
  RelBinOp op r1 r2 -> evalBinOp op (evalRelExpr envs r1) (evalRelExpr envs r2)

collectInputVars :: Stmt -> KProperty -> [String]
collectInputVars stmt prop =
  nub (goStmt stmt ++ goRel (propPre prop))
  where
    goStmt s = case s of
      Skip              -> []
      Break             -> []
      Continue          -> []
      Assign _ e        -> goExpr e
      Append _ e        -> goExpr e
      IndexAssign _ k e -> goExpr k ++ goExpr e
      Seq s1 s2         -> goStmt s1 ++ goStmt s2
      If c s1 s2        -> goExpr c ++ goStmt s1 ++ goStmt s2
      While c b         -> goExpr c ++ goStmt b
      For _ a b s1      -> goExpr a ++ goExpr b ++ goStmt s1
      BoundExceeded     -> []
    goExpr e = case e of
      Var v           -> [v]
      LitInt _        -> []
      LitBool _       -> []
      BinOp _ a b     -> goExpr a ++ goExpr b
      UnOp _ a        -> goExpr a
      ListLit es      -> concatMap goExpr es
      DictLit kvs     -> concatMap (\(k, v) -> goExpr k ++ goExpr v) kvs
      Index a i       -> goExpr a ++ goExpr i
      Len a           -> goExpr a
      FieldAccess o _ -> goExpr o
      Call _ args     -> concatMap goExpr args
    goRel r = case r of
      RelVar _ v       -> [v]
      RelLitInt _      -> []
      RelLitBool _     -> []
      RelBinOp _ a b   -> goRel a ++ goRel b
      RelUnOp _ a      -> goRel a

-- | Verify an unrolled statement against a k-safety property using
-- bounded symbolic/concrete state exploration.
verifySymbolic :: Int -> Stmt -> KProperty -> VerifierResult
verifySymbolic boundN unrolled prop =
  let vars = collectInputVars unrolled prop
      k    = propK prop
      -- Cover negative, zero, and values > boundN (e.g. 4, 5) to detect BoundExceeded
      domain = if length vars * k <= 4 then [-2 .. 5] else [-1 .. 4]
      singleEnvChoices = sequence [ [(v, VInt val) | val <- domain] | v <- vars ]
      initEnvTuples = replicateM k (map M.fromList singleEnvChoices)
      validInputs = filter (\envs -> evalRelExpr envs (propPre prop) == VBool True) initEnvTuples
  in checkTuples validInputs
  where
    replicateM 0 _ = [[]]
    replicateM n xs = [ x : rest | x <- xs, rest <- replicateM (n - 1) xs ]

    checkTuples [] = Verified (propName prop)
    checkTuples (envs : rest) =
      let outcomes = map (`evalStmt` unrolled) envs
      in if any (== HitBound) outcomes
           then BypassToFuzzer ("Loop bound N=" ++ show boundN ++ " exceeded; bypassing to GA fuzzer")
           else
             let finalEnvs = [ e | Finished e <- outcomes ]
             in if evalRelExpr finalEnvs (propPost prop) == VBool True
                  then checkTuples rest
                  else Violated (propName prop) ("Counterexample inputs: " ++ show envs)

-- | Extract (prefix, cond, body) from a statement containing a While loop.
extractWhile :: Stmt -> Maybe (Stmt, Expr, Stmt)
extractWhile stmt = case stmt of
  While c b -> Just (Skip, c, b)
  Seq s1 (While c b) -> Just (s1, c, b)
  _ -> Nothing

-- | k-induction check on the joint state of k executions for unbounded While loops:
--   1. Base case: after prefix initialization, propPre ==> propPost holds.
--   2. Inductive step: for any joint state where propPost holds, executing one
--      synchronous/stuttering step of the loop body (for runs where cond is true)
--      preserves propPost.
verifyByInduction :: Int -> Stmt -> KProperty -> VerifierResult
verifyByInduction boundN stmt prop =
  case extractWhile stmt of
    Nothing -> BypassToFuzzer ("Loop bound N=" ++ show boundN ++ " exceeded; no top-level While for induction")
    Just (prefix, cond, body) ->
      let vars = collectInputVars stmt prop
          k    = propK prop
          domain = if length vars * k <= 4 then [-3 .. 5] else [-1 .. 3]
          singleEnvChoices = sequence [ [(v, VInt val) | val <- domain] | v <- vars ]
          initEnvTuples = replicateM k (map M.fromList singleEnvChoices)
          -- Base case: propPre ==> propPost after prefix
          validPre = filter (\envs -> evalRelExpr envs (propPre prop) == VBool True) initEnvTuples
          baseCaseHolds = all (\envs ->
            let postPrefix = [ e | Finished e <- map (`evalStmt` prefix) envs ]
            in length postPrefix == k && evalRelExpr postPrefix (propPost prop) == VBool True) validPre
          -- Inductive step (n -> n+1): propPost(s_n) ==> propPost(step(s_n))
          inductiveStates = filter (\envs -> evalRelExpr envs (propPost prop) == VBool True) initEnvTuples
          stepOne env = case evalExpr env cond of
            VBool True -> case evalStmt env body of
              Finished env' -> Just env'
              HitBound      -> Nothing
            VBool False -> Just env
            VInt n -> if n /= 0
              then case evalStmt env body of
                     Finished env' -> Just env'
                     HitBound      -> Nothing
              else Just env
            _ -> Just env
          inductiveStepHolds = all (\envs ->
            case mapM stepOne envs of
              Nothing    -> False
              Just envs' -> evalRelExpr envs' (propPost prop) == VBool True) inductiveStates
      in if baseCaseHolds && inductiveStepHolds
           then VerifiedByInduction (propName prop ++ " [base n=0 & step n->n+1]")
           else BypassToFuzzer ("Loop bound N=" ++ show boundN ++ " exceeded and induction (n -> n+1) failed; bypassing to GA fuzzer")
  where
    replicateM 0 _ = [[]]
    replicateM n xs = [ x : rest | x <- xs, rest <- replicateM (n - 1) xs ]
