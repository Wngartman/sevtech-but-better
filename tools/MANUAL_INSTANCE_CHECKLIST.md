# 0.0.4-prealpha manual acceptance entry point

The canonical procedure is [`docs/MANUAL_TEST_HANDOFF_v0.0.4.md`](../docs/MANUAL_TEST_HANDOFF_v0.0.4.md).

Exact-current v0.0.4 automation passes 122/122: core 47 across 16 suites, pack 70, and GameTests 5. Exact provider metadata covers 24 pins and 116 indexed sources; repository validation covers 386 release-candidate source files with protected owner-untracked files excluded. Final outputs are core `FB145FD1513F39B8D13211CCFC12609211A36605C982B0BFAD1F8E0BB2EEC5D8` (137,358 bytes), MRPACK `A6EB09B4C69A4964FDB8E21DF99D9A4E6481FA1D311D879100F64308A4F576AA` (179,225 bytes), server ZIP `69B389E4E2287230AE60B6EB5521968862A6B3157841571CD16EF899F83531B1` (185,076 bytes), and manifest `F8498182E0DBCDDC5DE3C13E6E0A9A94DC87E61A9C7A32F0DCE403BDC161E50E` (312 bytes). The canonical fresh isolated client imported into `SBB v0.0.4 Canonical Artifact`; world `SBB v0.0.4 Canonical Smoke` loaded 29 mods in Survival/Normal/commands-off at meadow `-2.5 / 110 / 6.5`. Exact-four EMI/Read the Ground rendering and two clean save/reloads passed during about 3m39 in-world over about 5m02 wall time. Nothing was collected and the route remains 0/12 quests. The exact-current matrix is 1/20 meadow startup/basic UI only; prior forest/jungle evidence is historical and not counted. Continue the route, remaining 19 starts, and exact server checks before acceptance.

The acceptance sequence is:

1. import the exact `A6EB09B4C69A4964FDB8E21DF99D9A4E6481FA1D311D879100F64308A4F576AA` MRPACK into a fresh isolated client and repeat the log scan;
2. before collection, require exactly four spawn-EMI entries and no Butchercraft Blood, water, lava, or milk, then begin the command-free survival route from natural ground materials through the first HT's TreeChop tree;
3. save/reload reconciliation;
4. at least 20 fresh starts across the required biome set, with jungle mandatory;
5. execute the dedicated-server start/shutdown/restart/reload cycle against the exact `69B389E4E2287230AE60B6EB5521968862A6B3157841571CD16EF899F83531B1` server ZIP and `FB145FD1513F39B8D13211CCFC12609211A36605C982B0BFAD1F8E0BB2EEC5D8` core; the exact server output has not yet been run;
6. two-player/team/late-join smoke; and
7. GUI scales 1–4 plus full provider visual/feedback review.

Use only uniquely named disposable instances and worlds. Never overwrite owner data, reuse a failed acceptance instance, bypass a deadlock with commands/creative, accept an EULA on the owner's behalf, expose a server publicly, or treat a build/log scan as gameplay acceptance.

The candidate has no completed survival route, completed 20-start matrix, exact-output dedicated-server execution, multiplayer, progression persistence, full live-visual, migration, or owner-acceptance gate recorded as passed. Final outputs are built/inspected, and the exact MRPACK passes bounded meadow startup/basic-UI/two-reload smoke. The exact-current matrix is 1/20 meadow startup/basic UI only; the route is 0/12 quests.
