<!--
Draft for the next release, not yet approved. At release preparation rename this file to
v<versionName>.md, add the release title and the opening sentence, and get the owner's approval.
-->
- **New license: GPL-3.0-or-later.** Back Button Hero now uses the GNU General Public License, version 3 or later, so it stays free and open for good. Forks must credit the original and use their own name. "Update & Help" in the settings shows the license notice and links to the full text.
- **Top app switcher with another home app.** With a frontend such as iiSU (or ES-DE, NeoStation, Cocoon, AYN's Odin launcher) set as the home app, the controller could not move through the top app switcher, and closing or opening it a second time could freeze touch and buttons until the controller-focus icon disappeared. The D-pad and stick work there now, A opens the selected app, Back returns to the app you came from, and opening and closing it again and again no longer freezes anything. Thanks for the detailed report and the videos!
- **Known issue: top app switcher.** A Reddit user reported that the Back shortcut for the top app switcher sometimes does nothing. I ran hundreds of test runs on a real Thor and could trigger it only very rarely, after many hours of uptime or under heavy load, so there is no fix yet. If it happens, restart the device. Thanks for the report!
