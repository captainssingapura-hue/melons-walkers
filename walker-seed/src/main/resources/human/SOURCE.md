# Where the seed came from

The files under `body/` are the standard body of MakeHuman, as the MPFB add-on (version 2.0.18) carries it:

- `base.obj`: the body, and the helper points that show where joints, clothes and hair belong;
- `sliders/macrodetails/`: how far each point moves for the main sliders (who, sex, age, muscle, weight, height,
  proportions), unchanged copies of MPFB's target files, the adult ones only;
- `bones.txt` and `weights.txt.gz`: the standard skeleton, each bone's ends as the middle of some of the body's
  points, and how much each bone moves each point, written out as text from MPFB's default rig.

The pictures under `skins/` are the skins of MakeHuman's system assets pack, each listed there as by
`makehuman_system` under CC0, here as JPEG pictures 2,048 points square:
https://static.makehumancommunity.org/assets/assetpacks/makehuman_system_assets.html

The folders `eyes/`, `eyebrows/`, `eyelashes/` and `hair/` are MakeHuman's own eyes, brows, lashes and ten
heads of hair: each a shape (`shape.obj`), how it is fitted to the standard body (`fit.txt`, MakeHuman's clothes
file) and its picture. Each fitting file says in its own first lines that the asset was released as CC0.

MPFB's licence file puts its base mesh, its targets and its rigs under CC0 1.0:
https://github.com/makehumancommunity/mpfb2/blob/master/LICENSE.md

Only CC0 material is kept in this project. Everyone made from it is an adult: age is never under a half.
