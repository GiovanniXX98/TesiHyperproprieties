module Main (main) where

import AST
import Parser (parseProgramFile)
import SmtLib (generateSmtLib2, isZ3Available, verifyWithZ3)
import Symbolic (verifyByInduction, verifySymbolic)
import System.Environment (getArgs)
import System.Exit (ExitCode(..), exitWith)
import Unroll (unrollStmt)

data Config = Config
  { cfgBound    :: Int
  , cfgJson     :: Bool
  , cfgSmt      :: Bool
  , cfgFile     :: Maybe FilePath
  , cfgProperty :: String
  }

defaultConfig :: Config
defaultConfig = Config
  { cfgBound    = 3
  , cfgJson     = False
  , cfgSmt      = False
  , cfgFile     = Nothing
  , cfgProperty = "monotonicity"
  }

parseArgs :: [String] -> Config -> Config
parseArgs [] cfg = cfg
parseArgs ("--json" : rest) cfg = parseArgs rest cfg { cfgJson = True }
parseArgs ("--smt"  : rest) cfg = parseArgs rest cfg { cfgSmt  = True }
parseArgs ("--file" : fp : rest) cfg = parseArgs rest cfg { cfgFile = Just fp }
parseArgs ("--property" : p : rest) cfg = parseArgs rest cfg { cfgProperty = p }
parseArgs ("--bound" : nStr : rest) cfg =
  case reads nStr of
    [(n, "")] -> parseArgs rest cfg { cfgBound = n }
    _         -> parseArgs rest cfg
parseArgs (_ : rest) cfg = parseArgs rest cfg

verifyProgram :: Int -> Bool -> Stmt -> KProperty -> IO VerifierResult
verifyProgram boundN useZ3 stmt prop = do
  let unrolled = unrollStmt boundN stmt
  res <- if useZ3
    then verifyWithZ3 unrolled prop
    else return (verifySymbolic boundN unrolled prop)
  case res of
    BypassToFuzzer _ -> return (verifyByInduction boundN stmt prop)
    other            -> return other

formatResultText :: String -> VerifierResult -> String
formatResultText label res = case res of
  Verified p            -> "[VERIFIED] " ++ label ++ " (" ++ p ++ ")"
  VerifiedByInduction p -> "[VERIFIED_BY_INDUCTION] " ++ label ++ " (" ++ p ++ ")"
  Violated p msg        -> "[VIOLATED] " ++ label ++ " (" ++ p ++ "): " ++ msg
  BypassToFuzzer r      -> "[BYPASS_TO_FUZZER] " ++ label ++ ": " ++ r

formatResultJson :: String -> VerifierResult -> String
formatResultJson label res =
  let (status, detail) = case res of
        Verified p            -> ("VERIFIED", p)
        VerifiedByInduction p -> ("VERIFIED_BY_INDUCTION", p)
        Violated p msg        -> ("VIOLATED", p ++ ": " ++ msg)
        BypassToFuzzer r      -> ("BYPASS_TO_FUZZER", r)
  in "{\"benchmark\":\"" ++ escapeJson label
     ++ "\",\"status\":\"" ++ status
     ++ "\",\"detail\":\"" ++ escapeJson detail ++ "\"}"

escapeJson :: String -> String
escapeJson = concatMap $ \c -> case c of
  '"'  -> "\\\""
  '\\' -> "\\\\"
  '\n' -> "\\n"
  _    -> [c]

main :: IO ()
main = do
  args <- getArgs
  let cfg = parseArgs args defaultConfig
  z3Avail <- isZ3Available

  case cfgFile cfg of
    Just fp -> do
      src <- readFile fp
      let (params, stmt) = parseProgramFile src
          prop = case cfgProperty cfg of
            "symmetry" ->
              let (x, y) = case params of
                    (a:b:_) -> (a, b)
                    (a:_)   -> (a, "y")
                    []      -> ("x", "y")
              in symmetry x y "out"
            "determinism" ->
              let x = case params of { (a:_) -> a; [] -> "x" }
              in determinism x "out"
            _ ->
              let x = case params of { (a:_) -> a; [] -> "x" }
              in monotonicity x "out"
      res <- verifyProgram (cfgBound cfg) z3Avail stmt prop
      if cfgJson cfg
        then putStrLn (formatResultJson fp res)
        else putStrLn (formatResultText fp res)
      exitWith ExitSuccess
    Nothing -> runBenchmarks cfg z3Avail

runBenchmarks :: Config -> Bool -> IO ()
runBenchmarks cfg z3Avail = do

  let benchmarks :: [(String, Stmt, KProperty)]
      benchmarks =
        [ ( "linear_monotonic"
          , Assign "out" (BinOp Add (Var "x") (LitInt 1))
          , monotonicity "x" "out"
          )
        , ( "for_loop_monotonic"
          , Seq (Assign "out" (LitInt 0))
                (For "i" (LitInt 0) (LitInt 3)
                  (Assign "out" (BinOp Add (Var "out") (Var "x"))))
          , monotonicity "x" "out"
          )
        , ( "symmetric_sum"
          , Assign "out" (BinOp Add (Var "x") (Var "y"))
          , symmetry "x" "y" "out"
          )
        , ( "deterministic_abs"
          , If (BinOp Gt (Var "x") (LitInt 0))
               (Assign "out" (Var "x"))
               (Assign "out" (UnOp Neg (Var "x")))
          , determinism "x" "out"
          )
        , ( "negation_violates_monotonicity"
          , Assign "out" (UnOp Neg (Var "x"))
          , monotonicity "x" "out"
          )
        , ( "unbounded_while_induction"
          , Seq (Assign "out" (Var "x"))
                (While (BinOp Gt (Var "x") (LitInt 0))
                  (Assign "x" (BinOp Sub (Var "x") (LitInt 1))))
          , monotonicity "x" "out"
          )
        , ( "unbounded_while_bypass"
          , Seq (Assign "out" (LitInt 0))
                (While (BinOp Gt (Var "x") (LitInt 0))
                  (Seq (Assign "x" (BinOp Sub (Var "x") (LitInt 1)))
                       (Assign "out" (BinOp Add (Var "out") (LitInt 1)))))
          , monotonicity "x" "out"
          )
        ]

  if cfgSmt cfg
    then case benchmarks of
      ((lbl, stmt, prop):_) -> do
        putStrLn $ "; SMT-LIB2 for " ++ lbl
        putStrLn $ generateSmtLib2 (unrollStmt (cfgBound cfg) stmt) prop
      [] -> return ()
    else do
      results <- mapM (\(lbl, stmt, prop) -> do
        r <- verifyProgram (cfgBound cfg) z3Avail stmt prop
        return (lbl, r)) benchmarks

      if cfgJson cfg
        then do
          putStrLn $ "{\"z3_available\":" ++ (if z3Avail then "true" else "false")
                  ++ ",\"bound\":" ++ show (cfgBound cfg)
                  ++ ",\"results\":[" ++ foldr1 (\a b -> a ++ "," ++ b) (map (uncurry formatResultJson) results) ++ "]}"
        else do
          putStrLn $ "Descartes-GA Static k-Safety Verifier (bound N=" ++ show (cfgBound cfg)
                  ++ ", z3=" ++ (if z3Avail then "enabled" else "symbolic-fallback") ++ ")"
          mapM_ (putStrLn . uncurry formatResultText) results

      exitWith ExitSuccess
