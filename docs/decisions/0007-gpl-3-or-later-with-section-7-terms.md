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
that tools and GitHub detect it. `NOTICE` holds the copyright, the "or later" statement and three
additional terms under GPL section 7:

1. **7(b):** copies and modified versions keep `NOTICE` and the copyright notices; a modified
   version credits "Thor Back Button Hero" by Denis Steinhorst with a link to the repository.
2. **7(c):** a modified version is marked as changed, is not presented as the original or an
   official release, and when distributed uses its own name, icon and Android application ID.
3. **7(e):** no rights to the names "Back Button Hero" / "Thor Back Button Hero" or the logo.

Project-owned files that carry a header use `SPDX-License-Identifier: GPL-3.0-or-later`. Copies
obtained before the change, including releases up to 2.1.1, stay available under 0BSD.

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
