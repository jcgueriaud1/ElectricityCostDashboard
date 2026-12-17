# Product video script: "Liukuri, from spot price to your own bill" (draft)

An English product video script modelled on the Finnish walkthrough
[Liukuri Live 26.1.2024](https://youtu.be/Y4Uo0EcBMMI), which the app's own "Videos / help" view embeds.

**Sources.** The video itself could not be reached from the sandbox (YouTube is blocked there), so this script is
not a translation of what is said in it. It follows the outline the video's description gives in the app
(`help.liukuri-presentation-description`): what Liukuri is, a short history, how to use it, general tips, the concepts
of **price fixing** (*hintakiinnitys*, "Locked price" in the English UI) and **consumption impact** (*kulutusvaikutus*,
"Spot difference" / "Cost effect"), and the author's view on electricity contracts. The screens, labels and steps come
from the application's code and translations. Lines marked **[from the video]** need the author's own words: fill
them from the walkthrough, or leave the scene out.

**Format.** Each scene lists what happens on screen, the narration (one caption each, short enough to read in a few
seconds), and the callouts. It maps onto `ProductVideo`: `title`, `narrate`, `annotate`, `scene(Pace.SLOW, ...)` and
`outro`, as in `LiukuriProductVideoTest`. Target length: about 2½ minutes.

---

## 0. Title card

- **Title:** Liukuri
- **Subtitle:** Finnish electricity spot prices, and what they mean for your bill

## 1. What Liukuri is — Chart view (`/`)

On screen: the chart view opens on the last week of prices.

| Narration | Callout |
|---|---|
| Liukuri shows the Finnish spot price of electricity, from Nord Pool, VAT included. | — |
| At the top: the price now, in the next hour, today's and the week's averages. | "Price now" |
| The chart sets the price against Finland's production and consumption, from Fingrid. | the chart |
| Wind power matters most: the more wind, the cheaper the hour. The dotted line is the wind forecast. | legend "Wind production estimate" |
| The price prediction shows where prices are heading beyond tomorrow. | legend "Price prediction" |

Action: click the zoom buttons "1d", then "7d".

## 2. Why Liukuri exists — [from the video]

On screen: the chart, or a title card.

| Narration | Callout |
|---|---|
| **[from the video]** One or two lines on why the author built Liukuri and how it started. | — |

Can be left out of a short product video.

## 3. Today and tomorrow — List view (`/lista`)

Action: open "List" from the menu.

| Narration | Callout |
|---|---|
| The list gives every quarter hour of today, and of tomorrow once Nord Pool publishes it in the afternoon. | today's heading |
| The current quarter hour is marked. Colours tell cheap hours from expensive ones at a glance. | "Now" marker |

## 4. When electricity is cheap — Hourly prices and Daily hourly prices

Action: open "Hourly Prices".

| Narration | Callout |
|---|---|
| Hourly Prices averages each hour of the day over a period you choose. | the chart |
| Nights are usually cheapest; mornings and early evenings the most expensive. | the grid's rows 7–9 and 17–19 |

Action: open "Daily hourly prices".

| Narration | Callout |
|---|---|
| The same by weekday, with the weekday and weekend averages side by side. | "Mon - Fri" and "Sat - Sun" columns |
| **Tip:** move what can wait — laundry, the dishwasher, charging the car — to the cheap hours. | — |

## 5. Your own consumption — Calculator (`/laskuri`)

Action: open "Calculator", then open "Click to show/hide help".

| Narration | Callout |
|---|---|
| The calculator answers the real question: what did my consumption cost? | — |
| Download your hourly consumption from Fingrid Datahub, the national data hub, and drop the file here. | the upload |

Action: upload the Datahub CSV.

| Narration | Callout |
|---|---|
| The period is read from the file. Add your contract's spot margin if you have one. | "Start period", "Spot margin" |

Action: tick "Fixed price" and "Locked price" in "Select calculations", fill in a price for each, then "Calculate costs".

| Narration | Callout |
|---|---|
| To compare contracts, add a fixed price, or a locked price. | "Select calculations" |

## 6. Consumption impact — the Summary

On screen: the "Summary" section and the monthly grid.

| Narration | Callout |
|---|---|
| Your own spot average is weighted by when you used electricity. | "Average spot price (incl. margin)" |
| The spot difference compares it with the market's plain average. | "Spot difference" |
| Negative means you used electricity when it was cheap: your timing saved money. | "Spot difference" |
| Month by month, you see where your timing worked and where it did not. | the monthly grid |

## 7. Price fixing — Locked price

On screen: the "Locked price" section of the results.

| Narration | Callout |
|---|---|
| Some spot contracts let you lock the price for coming months: price fixing. | "Locked price" |
| Liukuri shows what the locked price would have cost against spot, on your own consumption. | "Locked price cost" |

## 8. Which contract? — [from the video]

On screen: the Summary, with spot, fixed and locked totals side by side.

| Narration | Callout |
|---|---|
| Spot, fixed or locked: the calculator compares them on your own past consumption. | the totals |
| **[from the video]** The author's view of a sensible contract in the current situation. | — |

A product video should not recommend a contract or a company: keep the first line, and drop or reword the second.

## 9. Stay ahead — Notifications and settings (optional)

| Narration | Callout |
|---|---|
| Liukuri can send a notification when prices change direction. | "Notifications" menu entry |
| It speaks Finnish and English. | the language button |

## 10. Outro

- **Title:** Liukuri
- **Subtitle:** liukuri.fi

---

## Notes for recording it as a test

- Scenes 1, 3, 4, 5 and 6 can be recorded with the current tests' finders: `LiukuriProductVideoTest` already covers
  1, 3, 4 (Hourly Prices) and 5.
- Scene 5's "Fixed price" and "Locked price" inputs: the checkboxes are findable, but the price fields are superfields
  `SuperDoubleField`s, which the Unified finders do not know. Typing into them needs the Playwright escape hatch,
  like "Spot margin".
- Scene 6 needs consumption whose timing differs from the market average, to show a non-zero spot difference: the
  bundled `consumption.csv` (2022) is enough: the offline fixture keeps the price history, shifted by whole weeks.
- Scene 9's notifications need a Web Push subscription, which no test browser grants: show the menu entry only.
- The narration lines are kept short, so each caption's reading time stays a few seconds; the whole script runs about
  2½ minutes at the tool's reading pace.
