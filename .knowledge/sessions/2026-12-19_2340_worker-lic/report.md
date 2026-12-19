# LGPL-3.0 audit (worker lic) - not legal advice
LGPL-3.0 adds to GPL-3.0, so GPL sections apply. Fix commits: a4d3c6e43, ed48f245c (mc/1.21.1 line only, not pushed).

| Requirement | Status | Evidence | Fix |
|---|---|---|---|
| Both license texts in repo (LGPL 4b, GPL 4) | OK | LICENSE same blob as upstream; LICENSE.GPL 674 lines; same on all mc/* | none |
| Modified notice + date (GPL 5a) | OK, improved | NOTICE had start date 2026-10-14 | latest release date, shapes/bugfix changes; README + description say it too |
| Says it is under this license (GPL 5b) | OK | NOTICE, README, mods.json LGPL-3.0-only (upstream "LGPL v3") | none |
| Name original work/author, link upstream | OK | NOTICE, README, descriptions | none |
| Keep notices (GPL 4, 5) | OK | upstream has no file headers; Embeddium credit in ModelUtils kept | none |
| Asset license | OK | upstream 1.21 and 26.1 have one LICENSE, no separate asset license | none |
| License texts with jar (GPL 4/6, LGPL 4b) | WAS MISSING | old 1.1.6 jar: no LICENSE/NOTICE; build.gradle never added them | build.gradle: all Jar tasks; rebuilt, files byte-identical |
| fabric.mod.json license, sources | OK | LGPL-3.0-only, contact.sources | none |
| Bundled libs (MPL 3.2, LGPL 4) | OK, improved | JiJ: forgeconfigapiport 21.1.6 (MPL-2.0; NeoForge classes LGPL-2.1) > nightconfig core+toml 3.8.0 (LGPL-3.0); license files inside | NOTICE/description name them + source links |
| Source for each file (GPL 6d) | OPEN (lead) | repo has 0 tags; unpushed branches have no source online | push branch + tag per uploaded version BEFORE publishing texts |
| CurseForge license field, source link | OK | page shows "LGPLv3", Source -> repo | user: add Issues link |
| CurseForge description | GAPS | no license/source section; says 1.21.1 only, 236 blocks (repo says 269) | paste docs/curseforge/dist/curseforge-description-final.md |
| Listing banner link | was broken | pointed to branch 1.21.1-fabric | mc/1.21.1 |
| (1) XFactHD not under "authors" | fixed | was authors:[XFactHD] | authors: navrelis; "Original mod by XFactHD, who is not affiliated" |
| (2) Unofficial line near top | fixed | README, NOTICE, template, listing, final description | exact lead wording |
| (3) Not listed as member/author | CF OK; GitHub: see below | CF team Navrelis, DerZocker42; collaborators same; GitHub "Contributors" shows XFactHD from upstream commit history | keep history (user's call; rewriting would remove authorship record) |
| (4) No upstream branding; name | OK / user's call | own logo, icon, banner; name "FramedBlocks Fabric (Unofficial)", CF title "(Unofficial Port)" | below |
