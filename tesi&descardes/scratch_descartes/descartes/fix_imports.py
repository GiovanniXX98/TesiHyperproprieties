import glob
import os

for hs_file in glob.glob('/home/giovanni/Scrivania/tesi/TesiHyperproprieties/tesi&descardes/scratch_descartes/descartes/src/Analysis/*.hs'):
    with open(hs_file, 'r') as f:
        content = f.read()
    if 'import Control.Monad (foldM)' not in content:
        lines = content.split('\n')
        for i, line in enumerate(lines):
            if line.startswith('module') and 'where' in line:
                lines.insert(i + 1, 'import Control.Monad (foldM)')
                break
        with open(hs_file, 'w') as f:
            f.write('\n'.join(lines))
