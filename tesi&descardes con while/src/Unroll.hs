module Unroll
  ( unrollStmt
  , hasBoundExceeded
  ) where

import AST

-- | Unroll all loops (While and For) up to bound N.
-- A `While cond body` is unrolled into N nested `If cond (body; ...) Skip`,
-- with `If cond BoundExceeded Skip` at the N+1-th level so we can detect
-- when a loop may exceed bound N and must be bypassed to the GA fuzzer.
unrollStmt :: Int -> Stmt -> Stmt
unrollStmt n stmt = case stmt of
  Skip -> Skip
  Assign v e -> Assign v e
  Append v e -> Append v e
  IndexAssign v k e -> IndexAssign v k e
  Break -> Break
  Continue -> Continue
  Seq s1 s2 -> Seq (unrollStmt n s1) (unrollStmt n s2)
  If c s1 s2 -> If c (unrollStmt n s1) (unrollStmt n s2)
  BoundExceeded -> BoundExceeded
  While c body ->
    let body' = unrollStmt n body
    in unrollWhile n c body'
  For var start end body ->
    let initStmt = Assign var start
        cond     = BinOp Lt (Var var) end
        incr     = Assign var (BinOp Add (Var var) (LitInt 1))
        body'    = unrollStmt n body
        whileEquiv = unrollWhile n cond (Seq body' incr)
    in Seq initStmt whileEquiv

unrollWhile :: Int -> Expr -> Stmt -> Stmt
unrollWhile 0 cond _ = If cond BoundExceeded Skip
unrollWhile k cond body =
  If cond (Seq body (unrollWhile (k - 1) cond body)) Skip

-- | Syntactic check whether BoundExceeded appears in an unrolled AST.
hasBoundExceeded :: Stmt -> Bool
hasBoundExceeded stmt = case stmt of
  BoundExceeded -> True
  Seq s1 s2     -> hasBoundExceeded s1 || hasBoundExceeded s2
  If _ s1 s2    -> hasBoundExceeded s1 || hasBoundExceeded s2
  _             -> False
