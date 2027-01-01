# MineShop

## Economy reset

- `/economyreset` immediately runs the configured economy reset.
- `/economyreset hologram set` places the native Paper text hologram at the player's location.
- `/economyreset hologram remove` removes the hologram and its saved location.

The hologram location and text lines are stored in `plugins/MineShop/data/economy-hologram.yml`.
When PlaceholderAPI is installed, MineShop registers `%mineshop_economyreset%`,
`%mineshop_economyreset_short%`, and `%mineshop_economyreset_date%`.