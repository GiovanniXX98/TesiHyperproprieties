module AST
  ( BinOp(..)
  , UnOp(..)
  , Expr(..)
  , Stmt(..)
  , RelExpr(..)
  , KProperty(..)
  , VerifierResult(..)
  , monotonicity
  , symmetry
  , determinism
  ) where

data BinOp
  = Add | Sub | Mul | Div | Mod
  | Eq | Neq | Lt | Le | Gt | Ge
  | And | Or
  deriving (Show, Eq)

data UnOp
  = Neg | Not | Abs
  deriving (Show, Eq)

data Expr
  = Var String
  | LitInt Integer
  | LitBool Bool
  | BinOp BinOp Expr Expr
  | UnOp UnOp Expr
  | ListLit [Expr]
  | DictLit [(Expr, Expr)]
  | Index Expr Expr
  | Len Expr
  | FieldAccess Expr String
  | Call String [Expr]
  deriving (Show, Eq)

data Stmt
  = Skip
  | Assign String Expr
  | Append String Expr
  | IndexAssign String Expr Expr
  | Seq Stmt Stmt
  | If Expr Stmt Stmt
  | While Expr Stmt
  | For String Expr Expr Stmt   -- ^ For var start end body (inclusive/exclusive: var < end)
  | Break
  | Continue
  | BoundExceeded               -- ^ Internal marker injected after N unrollings
  deriving (Show, Eq)

-- | Relational expression referencing (runIndex, varName)
data RelExpr
  = RelVar Int String
  | RelLitInt Integer
  | RelLitBool Bool
  | RelBinOp BinOp RelExpr RelExpr
  | RelUnOp UnOp RelExpr
  deriving (Show, Eq)

data KProperty = KProperty
  { propName :: String
  , propK    :: Int
  , propPre  :: RelExpr
  , propPost :: RelExpr
  } deriving (Show, Eq)

data VerifierResult
  = Verified String
  | VerifiedByInduction String
  | Violated String String   -- ^ property name, counterexample/reason
  | BypassToFuzzer String    -- ^ reason (e.g. loop bound N exceeded)
  deriving (Show, Eq)

-- | Helper: 2-safety monotonicity: x_0 <= x_1 ==> out_0 <= out_1
monotonicity :: String -> String -> KProperty
monotonicity inVar outVar = KProperty
  { propName = "monotonicity(" ++ inVar ++ " -> " ++ outVar ++ ")"
  , propK    = 2
  , propPre  = RelBinOp Le (RelVar 0 inVar) (RelVar 1 inVar)
  , propPost = RelBinOp Le (RelVar 0 outVar) (RelVar 1 outVar)
  }

-- | Helper: 2-safety symmetry: (x_0 == y_1 && y_0 == x_1) ==> out_0 == out_1
symmetry :: String -> String -> String -> KProperty
symmetry xVar yVar outVar = KProperty
  { propName = "symmetry(" ++ xVar ++ ", " ++ yVar ++ " -> " ++ outVar ++ ")"
  , propK    = 2
  , propPre  = RelBinOp And
                 (RelBinOp Eq (RelVar 0 xVar) (RelVar 1 yVar))
                 (RelBinOp Eq (RelVar 0 yVar) (RelVar 1 xVar))
  , propPost = RelBinOp Eq (RelVar 0 outVar) (RelVar 1 outVar)
  }

-- | Helper: 2-safety determinism: x_0 == x_1 ==> out_0 == out_1
determinism :: String -> String -> KProperty
determinism inVar outVar = KProperty
  { propName = "determinism(" ++ inVar ++ " -> " ++ outVar ++ ")"
  , propK    = 2
  , propPre  = RelBinOp Eq (RelVar 0 inVar) (RelVar 1 inVar)
  , propPost = RelBinOp Eq (RelVar 0 outVar) (RelVar 1 outVar)
  }
