import os
import shutil

src_dir = "/home/giovanni/Desktop/univr/tesi/classinew/scratch_descartes/benchmarks/pldi-16"
dest_dir = "/home/giovanni/Desktop/univr/tesi/classinew/tesi/esempi_aggiuntivi"

dirs = {
    "antisymmetry": os.path.join(dest_dir, "2-Safety_Antisymmetry"),
    "symmetry": os.path.join(dest_dir, "2-Safety_Symmetry"),
    "transitivity": os.path.join(dest_dir, "3-Safety_Transitivity")
}

for d in dirs.values():
    os.makedirs(d, exist_ok=True)

# Copy a few specific examples for the markdown
import glob

# Stackoverflow false files
so_files = glob.glob(f"{src_dir}/stackoverflow/*-false*.java")
for f in so_files:
    content = open(f).read()
    filename = os.path.basename(f)
    if "compare(" in content:
        # Put compare bugs in both or antisymmetry for now
        shutil.copy(f, os.path.join(dirs["antisymmetry"], filename))
    if "equals(" in content:
        shutil.copy(f, os.path.join(dirs["symmetry"], filename))

# Industrial equals
ind_eq = glob.glob(f"{src_dir}/industrial/equals/*.java")
for f in ind_eq:
    shutil.copy(f, os.path.join(dirs["symmetry"], os.path.basename(f)))

# Industrial comparators
ind_cmp = glob.glob(f"{src_dir}/industrial/comparators/*.java")
for f in ind_cmp:
    shutil.copy(f, os.path.join(dirs["antisymmetry"], os.path.basename(f)))

print("Done")
