{-# LANGUAGE NoRebindableSyntax #-}
{-# OPTIONS_GHC -fno-warn-missing-import-lists #-}
{-# OPTIONS_GHC -w #-}
module PackageInfo_descartes_ga (
    name,
    version,
    synopsis,
    copyright,
    homepage,
  ) where

import Data.Version (Version(..))
import Prelude

name :: String
name = "descartes_ga"
version :: Version
version = Version [0,1,0,0] []

synopsis :: String
synopsis = "Static k-safety verifier with bounded loop unrolling and GA fuzzer bypass"
copyright :: String
copyright = ""
homepage :: String
homepage = ""
