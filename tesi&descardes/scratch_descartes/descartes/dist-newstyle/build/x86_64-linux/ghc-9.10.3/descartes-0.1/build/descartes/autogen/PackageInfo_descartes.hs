{-# LANGUAGE NoRebindableSyntax #-}
{-# OPTIONS_GHC -fno-warn-missing-import-lists #-}
{-# OPTIONS_GHC -w #-}
module PackageInfo_descartes (
    name,
    version,
    synopsis,
    copyright,
    homepage,
  ) where

import Data.Version (Version(..))
import Prelude

name :: String
name = "descartes"
version :: Version
version = Version [0,1] []

synopsis :: String
synopsis = "Cartesian Hoare Logic Verifier "
copyright :: String
copyright = ""
homepage :: String
homepage = ""
