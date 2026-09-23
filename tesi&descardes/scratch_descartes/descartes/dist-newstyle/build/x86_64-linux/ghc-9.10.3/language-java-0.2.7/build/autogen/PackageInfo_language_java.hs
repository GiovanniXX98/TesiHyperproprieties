{-# LANGUAGE NoRebindableSyntax #-}
{-# OPTIONS_GHC -fno-warn-missing-import-lists #-}
{-# OPTIONS_GHC -w #-}
module PackageInfo_language_java (
    name,
    version,
    synopsis,
    copyright,
    homepage,
  ) where

import Data.Version (Version(..))
import Prelude

name :: String
name = "language_java"
version :: Version
version = Version [0,2,7] []

synopsis :: String
synopsis = "Manipulating Java source: abstract syntax, lexer, parser, and pretty-printer"
copyright :: String
copyright = ""
homepage :: String
homepage = "http://github.com/vincenthz/language-java"
