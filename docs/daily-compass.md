# Daily Compass — `feature/daily-compass`

An experimental branch that adds a more structured daily plan without turning the app into a clone of any reference product.

## What inspired it

The reference screenshots showed a few useful ideas:

- A simple daily focus page with a calorie target and macro split.
- A weight-loss pace selected during setup.
- A dietary style that shapes meal suggestions.
- Per-meal calorie guidance rather than just one daily total.

Those principles are used here with new names, copy, calculations, layout and visual language. No reference branding, screenshots, prose, scores or 21-day programmes were copied.

## What this branch adds

- **Daily Compass** card in Food: target macro mix, live macro progress and short focus notes that respond to the day's log.
- **Pace** in the nutrition profile: Gentle, Steady or Brisk. This changes the daily deficit and therefore the calorie and macro targets.
- **Meal-idea style** in the nutrition profile: Balanced, Vegetarian, Pescatarian or Plant-based. This filters the meal suggestions; logging any food remains unrestricted.
- **Meal guide ranges** in the Food Log: a suggested calorie range for each meal based on the daily target.
- **Two extra plant-forward meal ideas** so vegan meal suggestions have more than one option per meal.

## Deliberately not included

- No meal photographs or photo recognition. Meals are entered as text, quick picks, search results or custom foods, as before.
- No subscription tiers, paywalls, trial prices or financial questions.
- No copied Life Score or branded plan names.
- No new external services or dependencies.

## Notes

- The safety calorie floor remains in place; a larger pace deficit is still capped by that floor.
- Macro goals are guides, not medical advice.
- New preferences are nested in `nutritionProfile` (`pace`, `foodStyle`), included in cloud snapshots and backups, and cloud schema version is 4.
- The Daily Compass card follows the same starter-mode visibility as the other advanced Food cards.
