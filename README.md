# melons-walkers

Human figures for the melons' worlds: made here, and drawn and moved by the engine (innocent-melons) as any figure is.
Nothing in the engine is built on this project; demos and games to come are built on both.

- `walker-sheet`: a person's sheet, the figures an engine goes by (heights of joints and eyes, lengths, widths), and
  the usual woman's and man's.
- `walker-proxy`: a person's proxy, a plain figure of a score of pieces made from the sheet and nothing else. Every
  person, however fine, has one, and it is what the engine uses.

- `walker-seed`: the stored seed, CC0 only: the standard body, its main sliders, its bones and weights; `SOURCE.md`
  beside them says where each came from.
- `walker-body`: a person made from the seed by a recipe (adults only), measured into their sheet, their skin as
  meshes that bend to how their proxy is held.
- `walker-skeleton`: a person held by the engine's own simulated skeleton, and the walks people walk by.
- `walker-walk`: that proxy walked by the engine as its bots are (a simple gait whose feet are not planted, in the
  air, on jets, seated and lying), and a walk on the engine's bench for umbrella objects, among a table, rooms, a spiral ramp and furniture to
  sit and lie on: `mvn -o -q -pl walker-walk exec:java`, `-Dwalker=woman`.

To come: the stored seed (a free body, its sliders, bones and skins, CC0 only), people made from it by recipe and held
to their sheets, and clothes designed in code.

It builds on the engine's installed parts: install innocent-melons first, then `mvn -o install` here.
