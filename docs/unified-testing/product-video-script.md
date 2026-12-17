# Product video script: "Liukuri, from spot price to your own bill"

An English product video script made from the Finnish talk
[Liukuri Live 26.1.2024](https://youtu.be/Y4Uo0EcBMMI) (75 min), which the app's own "Videos / help" view embeds.

**Sources.**
- **The talk's full transcript**: Finnish automatic captions, from tactiq.io. Each scene gives the minutes it comes
  from, so it can be checked against the video.
- **The application's code and translations**: the talk is from January 2024, so every label, step and default here
  is today's. Where the app has changed since, the script follows the app and says so.

**What it keeps, and what it leaves out.** A product video shows the product, so the script keeps what the talk
shows and explains about Liukuri, in the order the talk takes. It leaves out:
- the speaker's personal background (0:01–6:20);
- the names of the people and companies in the talk: colleagues, contributors, the electricity companies whose
  offers it compares;
- one household's numbers: solar-panel prices and payback, electricity bills, usage statistics;
- the advice on which contract or company to choose. The talk itself says it is a personal view, not a
  recommendation (53:43); scene 9 keeps it neutral.

**Format.** Each scene lists what happens on screen, the narration (one caption each, short enough to read in a few
seconds), and the callouts. It maps onto `ProductVideo`: `title`, `narrate`, `annotate`, `scene(Pace.SLOW, ...)` and
`outro`, as in `LiukuriProductVideoTest`. Target length: about 3 minutes.

---

## 0. Title card

- **Title:** Liukuri
- **Subtitle:** Finnish electricity spot prices, and what they mean for your bill

## 1. Why Liukuri exists — 6:43–18:45, 20:49–22:21

On screen: a title card, "Autumn 2022", then the chart view.

| Narration | Callout |
|---|---|
| Liukuri started in the energy crisis of autumn 2022. | — |
| Its author's fixed-price contract was ending, and the next offer was about nine times the old price. | — |
| Was spot price the safer choice? The author built a calculator to find out, on their own consumption. | — |
| The answer was yes, and the calculator became Liukuri. | the price chart |
| The name is Finnish for a snow sled: its fox rides the price curve down. | the logo |
| Liukuri is open source, built with Vaadin, and improved by its users' own contributions. | the "Built with Vaadin" link in the menu |

## 2. Prices and the grid — Chart view (`/`) — 58:17–58:47, 59:49–1:01:21

On screen: the chart view, on the last week.

| Narration | Callout |
|---|---|
| The chart shows the Finnish spot price, VAT included, for the past week and the coming day. | "Price now" |
| Against it: Finland's production and consumption, from Fingrid's open data. | the chart |
| Wind sets the price: lots of wind, cheap electricity; little wind, expensive. | legend "Wind production" |
| Temperature observations and forecasts came from a user, through the open-source project. | legend "Temperature observations and forecast" |

Action: click the zoom buttons "1d", then "7d".

## 3. Planning the day — Column chart, Pörssisähkö group, List — 1:12:54–1:14:58

Action: open "Column chart".

| Narration | Callout |
|---|---|
| The column chart is for planning the day: when to charge, heat or run the sauna. | the chart |
| Colours compare each hour with the average: the cheapest, below average, above average. | the chart |

Action: open "Pörssisähkö group".

| Narration | Callout |
|---|---|
| This view uses fixed limits instead: under 5, under 10, and over 10 cents per kWh. | the chart |

Action: open "List".

| Narration | Callout |
|---|---|
| Prefer a list to a graph? Every quarter hour of today and tomorrow, the current one marked. | "Now" marker |

## 4. Your consumption from Datahub — Calculator (`/laskuri`) — 23:57–29:36

The question users ask most, says the talk: how does the calculator work, and where does the file come from?

Action: open "Calculator", then "Click to show/hide help".

| Narration | Callout |
|---|---|
| The calculator works on your own consumption, from Fingrid Datahub. | "Open Datahub" |
| Datahub holds the hourly consumption of every electricity contract in Finland, whatever your company. | — |
| Log in with your bank credentials, pick your contract, and open energy reporting. | the help's steps 1 and 2 |
| Download the data: the first metering point is your consumption, a second one your solar production. | the help's step 2b |
| Drop the file here. A tick tells you Liukuri could read it. | the upload |

Action: upload the Datahub CSV.

| Narration | Callout |
|---|---|
| The period comes from the file. A day ends at 23:00, the start of its last hour. | "End period" |

## 5. What to compare — Select calculations — 30:39–34:46

Action: tick "Fixed price", "General transfer", "Night transfer" and "Locked price".

| Narration | Callout |
|---|---|
| Spot price is always calculated. Add what you want to compare it with. | "Select calculations" |
| A fixed price, to see whether a fixed contract would have been cheaper. | "Fixed price" |
| General or night transfer: which tariff suits the way you really use electricity? | "General transfer", "Night transfer" |
| Each field shows an example, so you know what kind of number goes in. | a price field's helper text |
| With solar panels, "Spot production price" values the surplus you sell. | "Spot production price" |

Action: fill in the prices, then "Calculate costs".

## 6. Reading the results — Summary and consumption profile — 35:17–39:52

| Narration | Callout |
|---|---|
| The summary puts the totals side by side: compare any line with the ones above and below it. | the "Summary" section |
| The chart below is your consumption profile: how much you use at each hour of the day. | the "Consumption / cost per hour" chart |
| The flat line is the period's average spot price. | legend "Spot average during period" |
| The other line is your price at each hour. Where it dips below the average, that hour lowered your price. | legend "Own spot average per hour (without margin)" |
| Move what you can to the hours below the line: heating, the car, the sauna. | — |

## 7. Consumption impact — 51:37–53:42

On screen: the "Spot difference" figure and the monthly grid.

| Narration | Callout |
|---|---|
| Your own average price is weighted by when you used electricity. | "Own avg. spot price (incl. margin)" |
| Compare it with the month's plain average: the difference is your consumption impact. | "Spot difference" |
| Own average 12.5 cents, market 13.5: an impact of −1 cent per kWh. | — |
| Negative means your timing saved money; positive, that it cost you. | "Spot difference" |

## 8. Price locking — 41:24–51:06

On screen: the "Locked price" results.

| Narration | Callout |
|---|---|
| Some spot contracts let you lock the average price of coming months in advance. | — |
| You still pay spot, so your consumption impact still counts, on top of the price you locked. | — |
| A lock of 8.5 cents with an impact of −1 makes 7.5 cents, plus the contract's margin. | — |
| Enter your locked price, and Liukuri compares it with spot on your own consumption. | "Locked price cost" |

## 9. Choosing a contract — 53:43–56:46

On screen: the summary, with spot, fixed and locked totals.

| Narration | Callout |
|---|---|
| Fixed, spot, or spot with price locking: Liukuri won't choose for you. | the totals |
| It shows what each would have cost on your own consumption, so the choice is yours. | — |

The talk goes further here: the author explains their own choice (spot price in summer, with solar panels, and a
locked price from October to March), and stresses that it is a personal view, not advice. A product video should
stay with the two lines above.

## 10. Price alerts — Notifications — 1:14:58–1:15:29

| Narration | Callout |
|---|---|
| Add Liukuri to your phone's home screen to get an alert when the price crosses your limit. | "Notifications" menu entry |

## 11. Outro

- **Title:** Liukuri
- **Subtitle:** liukuri.fi

---

## Where the app differs from the talk

- The calculator now starts with only the spot price selected; in the talk, electricity tax was on by default.
- The calculator's "Spot cost" bars are now hidden by default; in the talk they had to be switched off first.
- The talk's calculator ran on hourly prices only. Today there is also a "Price resolution" choice (hour or
  15 min); the script leaves it at its default.

## Recording

`LiukuriProductVideoTest` records this script, scene by scene (about 4.5 minutes with a voice):

```bash
./mvnw test -Pplaywright -Dvaadin.testing.video=on -Dtest=LiukuriProductVideoTest
```

The CI's "Product video" job records it and voices it with Piper. How it was recorded, and what differs from the
script:

- Scene 1's title card says "Autumn 2022 / The energy crisis".
- Scene 2: the legend callouts ("Wind production") are placed on the chart, since the legend items are drawn by
  Highcharts and a callout takes a component. A narration line was added for the zoom: "Zoom in on a single day, or
  look back over the whole week."
- Scene 4: the Datahub screens of the talk are on Fingrid's site, but the calculator's help embeds screenshots of
  them, so the video scrolls through the help's steps 2 and 2b.
- Scene 5's price inputs are superfields `SuperDoubleField`s, which the Unified finders do not know: the test types
  into them through Playwright. Prices used: fixed 9.5, locked 8.5, general transfer 5.26, day 5.11, night 3.12 c/kWh.
- Scenes 6 and 7 use the bundled `consumption.csv` (January to October 2022): its spot difference is −0.54 c/kWh,
  and the locked price total is 7.96 c/kWh. Scene 7's "Spot difference" callout points at the monthly results' column.
- Scene 10 shows the menu entry, then opens the view: its form needs a Web Push subscription, which no test browser
  grants.
- Narration in the video says "minus 1" where the script writes "−1", so that the voice reads it.
- The solar line of scene 5 is narrated over the "Spot production price" option; no production file is uploaded.
- Not in the talk, so left out: Hourly Prices, Daily hourly prices, Monthly Prices and History Chart.
