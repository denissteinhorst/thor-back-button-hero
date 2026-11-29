# 0007 — GPL-3.0-or-later with section 7 terms

- **Status:** accepted
- **Date:** 2026-11-29
- **Owner decision:** required (made by the owner)

## Context

Up to release 2.1.1 the project was distributed under 0BSD. 0BSD lets anyone take the code,
close it, rename it and sell it without any reference to the original. The owner wants the
project to stay open for good, as a community project, and wants forks to credit the original
instead of being passed off under another name. The owner is the sole copyright holder (apart
from automated dependency bumps), so the project can be relicensed.

## Decision

The project is licensed under GPL-3.0-or-later. `LICENSE` holds the unmodified GPL v3 text so
that tools and GitHub detect it. `ADDITIONAL_TERMS` holds the copyright, the "or later"
statement and three additional terms under GPL section 7. `THIRD_PARTY_NOTICES` lists the
third-party components. The layout and wording are shared with the owner's project TilesWM, so
both projects go out under the same terms:

1. **7(b):** every conveyed version, modified or not, keeps the attribution "Based on Thor Back
   Button Hero by Denis Steinhorst" with the repository link in its legal notices, and keeps all
   copyright notices, `ADDITIONAL_TERMS` and `LICENSE`.
2. **7(c):** a modified version is marked as changed, is not presented as the original, an
   official release or endorsed by the author, and when distributed uses its own Android
   application ID.
3. **7(e):** no rights to the names "Thor Back Button Hero" / "Back Button Hero", the logo or the
   app icon; forks use their own, unless the owner gives written permission.

Every project-owned source file carries an SPDX header with the copyright line. The app shows the
copyright, the license, the missing warranty and a link to the license text under "Update & Help".
Copies obtained before the change, including releases up to 2.1.1, stay available under 0BSD.

## Consequences

- Nobody can ship a closed version; every conveyed copy or fork is GPL with its source.
- Selling copies is still allowed by the GPL; the terms above only stop a fork from hiding its
  origin or using the project's name.
- New dependencies and third-party material must be GPL-3 compatible ([`AGENTS.md`](../../AGENTS.md)
  licensing section). Apache-2.0 (the Kotlin stdlib) and MIT (Three.js) are.
- Outside contributions arrive under GPL-3.0-or-later. Once they exist, a later relicensing needs
  every contributor's consent.

## Alternatives considered

- **Keep 0BSD:** does not meet the goal; closed and unattributed resale stays possible.
- **Plain GPL-3.0-or-later without section 7 terms:** keeps the code open but leaves the name
  and the reference to the original weaker.
- **A non-commercial license:** would forbid sale, but is not open source, is rejected by stores
  such as F-Droid and discourages contributors.
