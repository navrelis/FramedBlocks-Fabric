# Carry over / open (worker lic)
## Every mc/* branch (all 20 lack it), and port/* if released from
1. build.gradle: add the `tasks.withType(Jar)` hunk from a4d3c6e43 (before JavaCompile block).
2. fabric.mod.json: description/authors/contributors as in ed48f245c (keep each branch's depends).
3. README.md: top quote line + License section bullets. NOTICE.md: top line, modification date/version, "Source of a released file" bullet (that version's tag), Night Config + NeoForge bullets. Edit by hand: upstream base differs per branch (9.4.3 Forge for 1.19.x-1.20.4, 10.5.3 / 11.0.0 NeoForge).
4. LICENSE, LICENSE.GPL: identical everywhere, nothing to do.
## Before upload
- Not on origin: 1.19.2, 1.20.4, 1.21.4, 1.21.5, 1.21.8, 26.2, 26.3, 26.4 (and 1.20.1-shapes).
- mod_version mismatches: 1.19.2 (+mc1.19.4), 1.21.4 (+mc1.21.3), 1.21.5 (+mc1.21.8), 26.2/26.3/26.4 (1.0.0+mc1.21.11).
- Tag = mod_version = file version, on the exact commit built, e.g. `git tag 1.1.6+mc1.21.1 <commit>; git push origin 1.1.6+mc1.21.1`.
- Already uploaded files need tags too. Candidates (verify): 1.1.6+mc1.21.1 3aea56093 (jar built 10 min before the commit), 1.1.5 fd7ec97ff, 1.1.4 5fdbdb29a, 1.1.3 b77969fa9, 1.1.2 414f93f73, 1.1.0 ab4945f6d, 1.0.1 7d9b4b97a, 1.20.1: 1.0.3 7d963f47b, 1.0.2 299952feb, 1.0.1 4cb805f7f; 1.0.0 (both) to be found.
- If 1.1.6+mc1.21.1 is re-uploaded with license files, decide: new version 1.1.7 (clean tag match) or same number (tag the fixed commit).
- The description links tag 1.1.6+mc1.21.1: change if 1.21.1 ships as 1.1.7.
## User by hand on CurseForge
- Paste final description (Markdown), check preview; paste summary from docs/curseforge/summary.txt. License field already right; add Issues URL.
- Card 03 left out of the text (old picture says 236); re-upload docs/curseforge/dist/img/03-shapes.png if wanted. Cards say 1.21.1 only. Gallery not checked for text.
- GitHub repo description says 1.21.1 only; suggest adding "not affiliated".
## Needs user's judgment
- 12 files already on CurseForge have (by build.gradle; 1.1.6 checked) no license texts in the jar. Archive old ones or leave. GPL 8 gives reinstatement once a violation stops.
- Name: fine as a descriptive name with the disclaimers (LGPL gives no trademark right, and none was checked). Since the author wants no involvement, a distinct name (e.g. "Framed Shapes for Fabric, unofficial FramedBlocks port") lowers confusion; renaming the CF project is the user's decision.
- platform/* stand-ins mirror NeoForge class names (NeoForge is LGPL-2.1-only). 5 classes spot-checked look independently written; not compared line by line.
