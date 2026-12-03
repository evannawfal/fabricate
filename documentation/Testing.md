# Testing

## 1. Change History

| **Change Date** | **Modified Sections** | **Rationale** |
| --------------- | --------------------- | ------------- |
| 2026-10-18 | 2, 3, 4 | First version for CP1. Section 2 documents the back-end tests of all interfaces of the Clothing component (`/clothing`), how to run them, the GitHub Actions configuration and the coverage reports. Section 4 gives the end-to-end test design for the Upload Clothing Item use case. Section 3 is left for CP2, since the non-functional requirements are not finalized yet. |
| 2026-10-24 | 2.1.1, 2.5 | Added the mocked `describe` groups for the `/outfits` interfaces. `controllers/outfits.ts` is now fully covered: the mocked tests reach the update-after-concurrent-delete case, and an unreachable check was removed. |
| 2026-10-25 | 4 | Implemented the Upload Clothing Item end-to-end test (`UploadClothingTest.kt`) and added its logs. Each scenario is now a separate test so they don't depend on each other, and "the closet is unchanged" is checked against the back-end and the first card instead of by counting cards, since a large closet doesn't fit on screen. The test adds its photos to the photo library itself and removes them and any item it added afterwards. |
| 2026-10-29 | 2, 3 | Updated for CP2. Added `POST /avatar` and `POST /outfits/generate` to the back-end test table and the mocked components, and pointed every test link at the current line. Updated the commit hash, the run instructions and the coverage screenshots, added a report of every back-end test together with the reasons each file below 100% can't be fully covered, and covered the error handler's branches listed for CP2. Section 3 now names the two non-functional requirements that are tested automatically; their tests come with the features they measure. |
| 2026-11-03 | 2.1.1, 2.3, 2.5 | Updated the Clothing upload test documentation for required front and back photos. Added the front-photo upload failure case and documented cleanup attempts for both generated storage keys. |
| 2026-11-04 | 2, 4 | Final update for CP2. Added the friends, profile (`/users/me`), rooms, room Socket.IO and garment model interfaces to the back-end test table, completed the `POST /clothing` test cases for front and back photos, and pointed every test link at the submission commit. Updated the test counts, coverage screenshots and the reasons each file below 100% can't be fully covered. Section 4 now follows the two-photo Add Clothing Items use case and has a new log. |
| 2026-11-17 | 3 | Added the test of the clothing upload time requirement (`ClothingUploadTimeTest.kt`). It runs in the app against the deployed back-end, so all three non-functional requirements are now tested automatically. |
| 2026-11-17 | 4 | Added the Generate Daily Outfit end-to-end test (`GenerateOutfitTest.kt`), its scenario-to-test-step table and its logs. |
| 2026-11-19 | 4 | Added the Create Outfits in a Room end-to-end test (`JoinRoomTest.kt`), with the steps the second tester (User B) follows and its scenario-to-test-step table. It follows the room rules from #162: User A hosts, so User B adds an item from User A's closet, only User A sees "Save outfit", and the saved outfit holds both items. It also covers the new failure 4b (pull down to reload after missing an update) and checks that the Rooms screen shows when the room expires. |
| 2026-11-19 | 2 | Updated for CP3. Added the daily outfit post interfaces (`/posts` and `/posts/:id/like`), each with its own `describe` groups without and with mocks, and pointed every test link at the submission commit. Updated the test counts, coverage screenshots and the reasons each file below 100% can't be fully covered: new tests cover the garment model with a back photo, the post feed's storage and database failures and its timezone fallback, and the reference points loader; unreachable code was removed, and the avatar prototype viewer is left out of coverage like the other hand-run scripts. |
| 2026-11-19 | 2.5, 3 | Updated for the reworked closet gap analysis: the lines of `controllers/recommendations.ts` that only the mocked tests reach, and the closet analysis time test's description and log, since the analysis no longer uses category shares. |
| 2026-11-19 | 2.1.1, 2.5 | Replaced `POST /friends` with the friend request interfaces (`GET` and `POST /friends/requests`, `POST /friends/requests/:id/accept` and `DELETE /friends/requests/:id`) and added the Friend Request DB to the mocked components. `controllers/friends.ts` is now fully covered, so it was removed from the uncovered-branch table. |
| 2026-11-19 | 4 | The Create Outfits in a Room end-to-end test follows friend requests: User B must already be User A's friend, and failure 1a checks the new message pointing to the Profile screen, then sends User B a friend request to accept. It runs only when User B is User A's only friend. |
| 2026-11-19 | 2, 4 | Section 2 now describes the tests at `2281762`, the latest `main`, which includes the friend request tests: every test link points at that commit, and the test counts, coverage screenshots and the reasons each file is below 100% were updated from a new run. The garment test scripts and avatar prototype viewer removed in #179 are no longer described. Section 4: the Generate Daily Outfit test no longer says the app has no wash bin. |
| 2026-11-27 | 4 | Added end-to-end tests for the other five Manage Closet use cases: Browse Items, Edit Items, Remove Items, Add Items in Wash Bin and Remove Items from Wash Bin, so all six are tested. These use cases have no formal specification in Requirements_and_Design.md, so their scenarios are written from section 3.4 and what the app does; each has its scenario-to-test-step table, and the logs of one run of all five. The tests share helpers (`androidTest/.../support/`) that add their clothes and outfits through the back-end before opening the app, and turn the emulator's network off and on for the failures without a connection. |
| 2026-11-27 | 4 | Added end-to-end tests for Save Outfits and Browse Past Outfits, so all three Create Outfit use cases are tested, each with its scenarios, scenario-to-test-step table and logs. Their scenarios are written from section 3.4 and what the app does, as these use cases have no formal specification. The Generate Daily Outfit test now uses the shared test helpers, and scrolls to Save and Regenerate, which a long outfit pushes below the screen; its log is now from the same run as the other Create Outfit tests, on the Pixel 9 emulator (API 36). |
| 2026-11-28 | 2.5 | Removed `getBodyJoints()` from `avatar/partsSdf.ts`, which nothing called after the avatar viewer was removed, and added unit tests for its zero-length capsule and no-blend `smoothMin` guards, so the file is fully covered (#89). The garment pipeline's back-photo branch is explained as computed but not yet applied. |
| 2026-11-30 | 4 | Added end-to-end tests for the other Friends and Social use cases: Add People in Friendlist, Remove People from Friendlist, Post Daily Outfits, Like Your Friend's Outfits, Create a Room, Join a Room, Leave a Room and Browse Room Owner's Outfit, each with its scenarios and scenario-to-test-step table, and the logs of a run with the tester alone. The scenarios that need a second person use the same User B as the Create Outfits in a Room test, and are skipped without them. `JoinRoomTest` opens Rooms from the top bar, where it moved. |
| 2026-12-01 | 2.5 | `GET /recommendations` returns each gap's kind and pairings (issue #191), which moved the lines of `controllers/recommendations.ts` that only the mocked tests reach. |
| 2026-12-01 | 2.5, 4 | Hosts choose what to share from their closet when creating a room (issue #188). Updated the line numbers of the uncovered branches in `controllers/rooms.ts` and `sockets/rooms.ts`, and use case 3 steps 1 and 3 in the Create Outfits in a Room test. `JoinRoomTest` and `CreateRoomTest` keep the default, sharing the whole closet. |
| 2026-12-02 | 4 | The end-to-end tests now pass reliably through `scripts/run-frontend-e2e-tests.sh` (#211): the script runs from a clean checkout, the tests sign the tester in again before the 30-minute session expires, remove leftover test data first, and retry outfit generation when it times out. Browse Past Outfits failure 2a (`outfitsThatCantLoad_canBeLoadedAgainOnceOnline`) is now ignored: it depends on the emulator's Wi-Fi reconnecting in time, which made it flaky, and the same error and retry are covered by `BrowseClosetTest` and `OutfitsScreenTest`. |

---

## 2. Back-end Test Specification: APIs

The back-end tests are documented in detail for all interfaces of the **Clothing** component: `POST /clothing`, `GET /clothing`, `GET /clothing/:id`, `PATCH /clothing/:id` and `DELETE /clothing/:id`. Every other interface (authentication, avatars, outfits, recommendations, friends, profiles, daily outfit posts and their likes, rooms with their live Socket.IO events, and garment models) is listed in the same table with its `describe` groups and mocked components. Each interface has its own `describe` group without mocks and one with mocks, apart from the few that have no component that can fail on its own.

### 2.1. Locations of Back-end Tests and Instructions to Run Them

#### 2.1.1. Tests

| **Interface** | **Describe Group Location, No Mocks** | **Describe Group Location, With Mocks** | **Mocked Components** |
| ------------- | ------------------------------------- | --------------------------------------- | --------------------- |
| POST /clothing | [`backend/tests/no-mock/clothing.test.ts#L28`](https://github.com/evannawfal/fabricate/blob/228176263ed8193debda2535b0ea3dec812cf229/backend/tests/no-mock/clothing.test.ts#L28) | [`backend/tests/mock/clothingUpload.test.ts#L96`](https://github.com/evannawfal/fabricate/blob/228176263ed8193debda2535b0ea3dec812cf229/backend/tests/mock/clothingUpload.test.ts#L96) | Clothing classifier (Claude API), Azure Blob Storage, Clothing DB |
| GET /clothing | [`backend/tests/no-mock/clothing.test.ts#L216`](https://github.com/evannawfal/fabricate/blob/228176263ed8193debda2535b0ea3dec812cf229/backend/tests/no-mock/clothing.test.ts#L216) | [`backend/tests/mock/clothing.test.ts#L38`](https://github.com/evannawfal/fabricate/blob/228176263ed8193debda2535b0ea3dec812cf229/backend/tests/mock/clothing.test.ts#L38) | Azure Blob Storage (photo links), Clothing DB |
| GET /clothing/:id | [`backend/tests/no-mock/clothing.test.ts#L370`](https://github.com/evannawfal/fabricate/blob/228176263ed8193debda2535b0ea3dec812cf229/backend/tests/no-mock/clothing.test.ts#L370) | [`backend/tests/mock/clothing.test.ts#L78`](https://github.com/evannawfal/fabricate/blob/228176263ed8193debda2535b0ea3dec812cf229/backend/tests/mock/clothing.test.ts#L78) | Clothing DB |
| PATCH /clothing/:id | [`backend/tests/no-mock/clothing.test.ts#L464`](https://github.com/evannawfal/fabricate/blob/228176263ed8193debda2535b0ea3dec812cf229/backend/tests/no-mock/clothing.test.ts#L464) | [`backend/tests/mock/clothing.test.ts#L99`](https://github.com/evannawfal/fabricate/blob/228176263ed8193debda2535b0ea3dec812cf229/backend/tests/mock/clothing.test.ts#L99) | Clothing DB |
| DELETE /clothing/:id | [`backend/tests/no-mock/clothing.test.ts#L669`](https://github.com/evannawfal/fabricate/blob/228176263ed8193debda2535b0ea3dec812cf229/backend/tests/no-mock/clothing.test.ts#L669) | [`backend/tests/mock/clothing.test.ts#L147`](https://github.com/evannawfal/fabricate/blob/228176263ed8193debda2535b0ea3dec812cf229/backend/tests/mock/clothing.test.ts#L147) | Clothing DB |
| POST /clothing/:id/generate | [`backend/tests/no-mock/clothingModel.test.ts#L23`](https://github.com/evannawfal/fabricate/blob/228176263ed8193debda2535b0ea3dec812cf229/backend/tests/no-mock/clothingModel.test.ts#L23) | [`backend/tests/mock/clothingModel.test.ts#L87`](https://github.com/evannawfal/fabricate/blob/228176263ed8193debda2535b0ea3dec812cf229/backend/tests/mock/clothingModel.test.ts#L87) | Garment model generation, Azure Blob Storage, Clothing DB |
| GET /clothing/:id/model | [`backend/tests/no-mock/clothingModel.test.ts#L65`](https://github.com/evannawfal/fabricate/blob/228176263ed8193debda2535b0ea3dec812cf229/backend/tests/no-mock/clothingModel.test.ts#L65) | [`backend/tests/mock/clothingModel.test.ts#L367`](https://github.com/evannawfal/fabricate/blob/228176263ed8193debda2535b0ea3dec812cf229/backend/tests/mock/clothingModel.test.ts#L367) | Azure Blob Storage (model link), Clothing DB |
| POST /auth/google | [`backend/tests/no-mock/auth.test.ts#L20`](https://github.com/evannawfal/fabricate/blob/228176263ed8193debda2535b0ea3dec812cf229/backend/tests/no-mock/auth.test.ts#L20) | [`backend/tests/mock/auth.test.ts#L47`](https://github.com/evannawfal/fabricate/blob/228176263ed8193debda2535b0ea3dec812cf229/backend/tests/mock/auth.test.ts#L47) | Google Authentication API, User DB |
| POST /avatar | [`backend/tests/no-mock/avatar.test.ts#L24`](https://github.com/evannawfal/fabricate/blob/228176263ed8193debda2535b0ea3dec812cf229/backend/tests/no-mock/avatar.test.ts#L24) | [`backend/tests/mock/avatar.test.ts#L60`](https://github.com/evannawfal/fabricate/blob/228176263ed8193debda2535b0ea3dec812cf229/backend/tests/mock/avatar.test.ts#L60) | Avatar generation, Azure Blob Storage, User DB |
| POST /outfits | [`backend/tests/no-mock/outfits.test.ts#L29`](https://github.com/evannawfal/fabricate/blob/228176263ed8193debda2535b0ea3dec812cf229/backend/tests/no-mock/outfits.test.ts#L29) | [`backend/tests/mock/outfits.test.ts#L52`](https://github.com/evannawfal/fabricate/blob/228176263ed8193debda2535b0ea3dec812cf229/backend/tests/mock/outfits.test.ts#L52) | Outfit DB, Clothing DB |
| POST /outfits/generate | [`backend/tests/no-mock/outfitGeneration.test.ts#L26`](https://github.com/evannawfal/fabricate/blob/228176263ed8193debda2535b0ea3dec812cf229/backend/tests/no-mock/outfitGeneration.test.ts#L26) | [`backend/tests/mock/outfitGeneration.test.ts#L73`](https://github.com/evannawfal/fabricate/blob/228176263ed8193debda2535b0ea3dec812cf229/backend/tests/mock/outfitGeneration.test.ts#L73) | Outfit generator (Claude API), Weather service (OpenWeather), Clothing DB |
| GET /outfits | [`backend/tests/no-mock/outfits.test.ts#L172`](https://github.com/evannawfal/fabricate/blob/228176263ed8193debda2535b0ea3dec812cf229/backend/tests/no-mock/outfits.test.ts#L172) | [`backend/tests/mock/outfits.test.ts#L101`](https://github.com/evannawfal/fabricate/blob/228176263ed8193debda2535b0ea3dec812cf229/backend/tests/mock/outfits.test.ts#L101) | Outfit DB, Clothing DB, Azure Blob Storage (photo links) |
| GET /outfits/:id | [`backend/tests/no-mock/outfits.test.ts#L217`](https://github.com/evannawfal/fabricate/blob/228176263ed8193debda2535b0ea3dec812cf229/backend/tests/no-mock/outfits.test.ts#L217) | [`backend/tests/mock/outfits.test.ts#L158`](https://github.com/evannawfal/fabricate/blob/228176263ed8193debda2535b0ea3dec812cf229/backend/tests/mock/outfits.test.ts#L158) | Outfit DB |
| PATCH /outfits/:id | [`backend/tests/no-mock/outfits.test.ts#L279`](https://github.com/evannawfal/fabricate/blob/228176263ed8193debda2535b0ea3dec812cf229/backend/tests/no-mock/outfits.test.ts#L279) | [`backend/tests/mock/outfits.test.ts#L178`](https://github.com/evannawfal/fabricate/blob/228176263ed8193debda2535b0ea3dec812cf229/backend/tests/mock/outfits.test.ts#L178) | Outfit DB |
| DELETE /outfits/:id | [`backend/tests/no-mock/outfits.test.ts#L434`](https://github.com/evannawfal/fabricate/blob/228176263ed8193debda2535b0ea3dec812cf229/backend/tests/no-mock/outfits.test.ts#L434) | [`backend/tests/mock/outfits.test.ts#L246`](https://github.com/evannawfal/fabricate/blob/228176263ed8193debda2535b0ea3dec812cf229/backend/tests/mock/outfits.test.ts#L246) | Outfit DB |
| GET /recommendations | [`backend/tests/no-mock/recommendations.test.ts#L27`](https://github.com/evannawfal/fabricate/blob/228176263ed8193debda2535b0ea3dec812cf229/backend/tests/no-mock/recommendations.test.ts#L27) | [`backend/tests/mock/recommendations.test.ts#L73`](https://github.com/evannawfal/fabricate/blob/228176263ed8193debda2535b0ea3dec812cf229/backend/tests/mock/recommendations.test.ts#L73) | Online store catalog (Serper), Clothing DB |
| GET /friends | [`backend/tests/no-mock/friends.test.ts#L24`](https://github.com/evannawfal/fabricate/blob/228176263ed8193debda2535b0ea3dec812cf229/backend/tests/no-mock/friends.test.ts#L24) | [`backend/tests/mock/friends.test.ts#L40`](https://github.com/evannawfal/fabricate/blob/228176263ed8193debda2535b0ea3dec812cf229/backend/tests/mock/friends.test.ts#L40) | User DB |
| DELETE /friends/:id | [`backend/tests/no-mock/friends.test.ts#L86`](https://github.com/evannawfal/fabricate/blob/228176263ed8193debda2535b0ea3dec812cf229/backend/tests/no-mock/friends.test.ts#L86) | [`backend/tests/mock/friends.test.ts#L55`](https://github.com/evannawfal/fabricate/blob/228176263ed8193debda2535b0ea3dec812cf229/backend/tests/mock/friends.test.ts#L55) | User DB |
| GET /friends/requests | [`backend/tests/no-mock/friendRequests.test.ts#L41`](https://github.com/evannawfal/fabricate/blob/228176263ed8193debda2535b0ea3dec812cf229/backend/tests/no-mock/friendRequests.test.ts#L41) | [`backend/tests/mock/friendRequests.test.ts#L47`](https://github.com/evannawfal/fabricate/blob/228176263ed8193debda2535b0ea3dec812cf229/backend/tests/mock/friendRequests.test.ts#L47) | User DB, Friend Request DB |
| POST /friends/requests | [`backend/tests/no-mock/friendRequests.test.ts#L83`](https://github.com/evannawfal/fabricate/blob/228176263ed8193debda2535b0ea3dec812cf229/backend/tests/no-mock/friendRequests.test.ts#L83) | [`backend/tests/mock/friendRequests.test.ts#L62`](https://github.com/evannawfal/fabricate/blob/228176263ed8193debda2535b0ea3dec812cf229/backend/tests/mock/friendRequests.test.ts#L62) | User DB, Friend Request DB |
| POST /friends/requests/:id/accept | [`backend/tests/no-mock/friendRequests.test.ts#L166`](https://github.com/evannawfal/fabricate/blob/228176263ed8193debda2535b0ea3dec812cf229/backend/tests/no-mock/friendRequests.test.ts#L166) | [`backend/tests/mock/friendRequests.test.ts#L113`](https://github.com/evannawfal/fabricate/blob/228176263ed8193debda2535b0ea3dec812cf229/backend/tests/mock/friendRequests.test.ts#L113) | User DB, Friend Request DB |
| DELETE /friends/requests/:id | [`backend/tests/no-mock/friendRequests.test.ts#L246`](https://github.com/evannawfal/fabricate/blob/228176263ed8193debda2535b0ea3dec812cf229/backend/tests/no-mock/friendRequests.test.ts#L246) | [`backend/tests/mock/friendRequests.test.ts#L141`](https://github.com/evannawfal/fabricate/blob/228176263ed8193debda2535b0ea3dec812cf229/backend/tests/mock/friendRequests.test.ts#L141) | Friend Request DB |
| GET /users/me | [`backend/tests/no-mock/users.test.ts#L20`](https://github.com/evannawfal/fabricate/blob/228176263ed8193debda2535b0ea3dec812cf229/backend/tests/no-mock/users.test.ts#L20) | [`backend/tests/mock/users.test.ts#L28`](https://github.com/evannawfal/fabricate/blob/228176263ed8193debda2535b0ea3dec812cf229/backend/tests/mock/users.test.ts#L28) | User DB |
| PATCH /users/me | [`backend/tests/no-mock/users.test.ts#L46`](https://github.com/evannawfal/fabricate/blob/228176263ed8193debda2535b0ea3dec812cf229/backend/tests/no-mock/users.test.ts#L46) | [`backend/tests/mock/users.test.ts#L28`](https://github.com/evannawfal/fabricate/blob/228176263ed8193debda2535b0ea3dec812cf229/backend/tests/mock/users.test.ts#L28) | User DB |
| POST /posts | [`backend/tests/no-mock/posts.test.ts#L27`](https://github.com/evannawfal/fabricate/blob/228176263ed8193debda2535b0ea3dec812cf229/backend/tests/no-mock/posts.test.ts#L27) | [`backend/tests/mock/posts.test.ts#L65`](https://github.com/evannawfal/fabricate/blob/228176263ed8193debda2535b0ea3dec812cf229/backend/tests/mock/posts.test.ts#L65) | Azure Blob Storage, Post DB |
| GET /posts | [`backend/tests/no-mock/posts.test.ts#L159`](https://github.com/evannawfal/fabricate/blob/228176263ed8193debda2535b0ea3dec812cf229/backend/tests/no-mock/posts.test.ts#L159) | [`backend/tests/mock/posts.test.ts#L197`](https://github.com/evannawfal/fabricate/blob/228176263ed8193debda2535b0ea3dec812cf229/backend/tests/mock/posts.test.ts#L197) | Azure Blob Storage (photo links), Post DB |
| POST /posts/:id/like | [`backend/tests/no-mock/posts.test.ts#L254`](https://github.com/evannawfal/fabricate/blob/228176263ed8193debda2535b0ea3dec812cf229/backend/tests/no-mock/posts.test.ts#L254) | [`backend/tests/mock/posts.test.ts#L257`](https://github.com/evannawfal/fabricate/blob/228176263ed8193debda2535b0ea3dec812cf229/backend/tests/mock/posts.test.ts#L257) | Post DB |
| DELETE /posts/:id/like | [`backend/tests/no-mock/posts.test.ts#L349`](https://github.com/evannawfal/fabricate/blob/228176263ed8193debda2535b0ea3dec812cf229/backend/tests/no-mock/posts.test.ts#L349) | [`backend/tests/mock/posts.test.ts#L300`](https://github.com/evannawfal/fabricate/blob/228176263ed8193debda2535b0ea3dec812cf229/backend/tests/mock/posts.test.ts#L300) | Post DB |
| DELETE /posts/:id | [`backend/tests/no-mock/posts.test.ts#L414`](https://github.com/evannawfal/fabricate/blob/228176263ed8193debda2535b0ea3dec812cf229/backend/tests/no-mock/posts.test.ts#L414) | [`backend/tests/mock/posts.test.ts#L323`](https://github.com/evannawfal/fabricate/blob/228176263ed8193debda2535b0ea3dec812cf229/backend/tests/mock/posts.test.ts#L323) | Post DB, Azure Blob Storage |
| POST /rooms | [`backend/tests/no-mock/rooms.test.ts#L28`](https://github.com/evannawfal/fabricate/blob/228176263ed8193debda2535b0ea3dec812cf229/backend/tests/no-mock/rooms.test.ts#L28) | [`backend/tests/mock/rooms.test.ts#L49`](https://github.com/evannawfal/fabricate/blob/228176263ed8193debda2535b0ea3dec812cf229/backend/tests/mock/rooms.test.ts#L49) | Room DB, User DB |
| GET /rooms | [`backend/tests/no-mock/rooms.test.ts#L101`](https://github.com/evannawfal/fabricate/blob/228176263ed8193debda2535b0ea3dec812cf229/backend/tests/no-mock/rooms.test.ts#L101) | [`backend/tests/mock/rooms.test.ts#L88`](https://github.com/evannawfal/fabricate/blob/228176263ed8193debda2535b0ea3dec812cf229/backend/tests/mock/rooms.test.ts#L88) | Room DB |
| GET /rooms/:id | [`backend/tests/no-mock/rooms.test.ts#L158`](https://github.com/evannawfal/fabricate/blob/228176263ed8193debda2535b0ea3dec812cf229/backend/tests/no-mock/rooms.test.ts#L158) | [`backend/tests/mock/rooms.test.ts#L103`](https://github.com/evannawfal/fabricate/blob/228176263ed8193debda2535b0ea3dec812cf229/backend/tests/mock/rooms.test.ts#L103) | Room DB |
| POST /rooms/:id/save | [`backend/tests/no-mock/rooms.test.ts#L205`](https://github.com/evannawfal/fabricate/blob/228176263ed8193debda2535b0ea3dec812cf229/backend/tests/no-mock/rooms.test.ts#L205) | [`backend/tests/mock/rooms.test.ts#L103`](https://github.com/evannawfal/fabricate/blob/228176263ed8193debda2535b0ea3dec812cf229/backend/tests/mock/rooms.test.ts#L103) | Room DB |
| Socket.IO: joining a room | [`backend/tests/no-mock/roomSockets.test.ts#L8`](https://github.com/evannawfal/fabricate/blob/228176263ed8193debda2535b0ea3dec812cf229/backend/tests/no-mock/roomSockets.test.ts#L8) | [`backend/tests/mock/roomSockets.test.ts#L32`](https://github.com/evannawfal/fabricate/blob/228176263ed8193debda2535b0ea3dec812cf229/backend/tests/mock/roomSockets.test.ts#L32) | Room DB |
| Socket.IO: `room:message` | [`backend/tests/no-mock/roomSockets.test.ts#L31`](https://github.com/evannawfal/fabricate/blob/228176263ed8193debda2535b0ea3dec812cf229/backend/tests/no-mock/roomSockets.test.ts#L31) | [`backend/tests/mock/roomSockets.test.ts#L48`](https://github.com/evannawfal/fabricate/blob/228176263ed8193debda2535b0ea3dec812cf229/backend/tests/mock/roomSockets.test.ts#L48) | Message DB |
| Socket.IO: `room:outfitUpdate` | [`backend/tests/no-mock/roomSockets.test.ts#L60`](https://github.com/evannawfal/fabricate/blob/228176263ed8193debda2535b0ea3dec812cf229/backend/tests/no-mock/roomSockets.test.ts#L60) | [`backend/tests/mock/roomSockets.test.ts#L63`](https://github.com/evannawfal/fabricate/blob/228176263ed8193debda2535b0ea3dec812cf229/backend/tests/mock/roomSockets.test.ts#L63) | Clothing DB |
| Socket.IO: `room:memberLeft` | [`backend/tests/no-mock/roomSockets.test.ts#L113`](https://github.com/evannawfal/fabricate/blob/228176263ed8193debda2535b0ea3dec812cf229/backend/tests/no-mock/roomSockets.test.ts#L113) | None needed (no database call that can fail on its own) | None |
| GET /health | [`backend/tests/no-mock/health.test.ts#L6`](https://github.com/evannawfal/fabricate/blob/228176263ed8193debda2535b0ea3dec812cf229/backend/tests/no-mock/health.test.ts#L6) | None needed (no external components) | None |

How the external components are mocked:

- **Clothing classifier (Claude API)**, **outfit generator (Claude API)**, **weather service (OpenWeather)** and **Azure Blob Storage**: the tests replace them with Jest stand-ins through `setClothingClassifier()`, `setOutfitGenerator()`, `setWeatherService()` and `setFileStorage()`. The stand-ins can return a result, throw an "unavailable" or "not clothing" error, report the weather as unavailable, or fail an upload. [`backend/tests/setupEnv.ts`](https://github.com/evannawfal/fabricate/blob/228176263ed8193debda2535b0ea3dec812cf229/backend/tests/setupEnv.ts) clears the services' credentials, so the tests never call the real services.
- **Online store catalog (Serper)**: the unit tests give `createSerperProvider()` a stand-in for `fetch`, so no search is sent to Serper, and `setCatalogService()` replaces the whole service. The cache is tested against the real in-memory MongoDB server. `backend/tests/setupEnv.ts` blanks `SERPER_API_KEY`, so tests never spend search credits.
- **Avatar generation** and **garment model generation**: `jest.unstable_mockModule()` replaces `exportAvatar()` and `processAndApplyGarment()`, so the mocked `POST /avatar` and `POST /clothing/:id/generate` tests can return a model or fail without generating one.
- **Clothing DB / Outfit DB / User DB / Friend Request DB / Room DB / Message DB / Post DB** (MongoDB): the tests without mocks use a real in-memory MongoDB server ([`backend/tests/helpers/database.ts`](https://github.com/evannawfal/fabricate/blob/228176263ed8193debda2535b0ea3dec812cf229/backend/tests/helpers/database.ts)). The mocked tests use `jest.spyOn()` on Mongoose model methods (for example `ClothingItem.create`, `find`, `findOne`, `findOneAndUpdate`, `exists`, and the same `Outfit`, `User`, `Room`, `Message` and `Post` methods) to make them throw a database error.
- **Socket.IO**: nothing is mocked. The room socket tests start the back-end's Socket.IO server and connect real Socket.IO clients over WebSocket, as the app does.
- **Google Authentication API**: `jest.spyOn(OAuth2Client.prototype, 'verifyIdToken')` returns a chosen Google profile.

[`backend/tests/mock/backImageUrl.test.ts`](https://github.com/evannawfal/fabricate/blob/228176263ed8193debda2535b0ea3dec812cf229/backend/tests/mock/backImageUrl.test.ts) also checks the back photo link in every response that includes clothing items: the closet, outfits, generated outfits, rooms and the `room:outfitUpdate` event.

**Test cases of the Clothing component**

Each test in the code is annotated with its input, expected status code, expected behavior and expected output (and the mock's behavior for mocked tests). All requests use a valid signed-in user unless the input says otherwise. The table below summarizes them.

**POST /clothing** (multipart form with required `photo` (front) and `backPhoto` (back) files)

| **Group** | **Test** | **Input** | **Status** | **Expected behavior and output** |
| --------- | -------- | --------- | ---------- | -------------------------------- |
| Unmocked | Missing token | No Authorization header | 401 | Nothing is saved; `{ error: "Missing token" }` |
| Unmocked | Missing photo | No file | 400 | Nothing is saved; error explaining the `photo` field |
| Unmocked | Missing front photo | Only the back photo | 400 | Nothing is saved; error explaining the `photo` field |
| Unmocked | Missing back photo | Only the front photo | 400 | Nothing is saved; error explaining the `backPhoto` field |
| Unmocked | Wrong form field | Photo sent under another field name | 400 | Nothing is saved; error naming the field |
| Unmocked | More than one front photo | Two files under `photo` | 400 | Nothing is saved; error naming the field |
| Unmocked | Unsupported front image type | GIF as the front photo | 400 | Nothing is saved; error listing JPEG, PNG and WebP |
| Unmocked | Unsupported back image type | GIF as the back photo | 400 | Nothing is saved; error naming the back image and listing JPEG, PNG and WebP |
| Unmocked | Front photo too large | Front photo of 5 MB + 1 byte | 413 | Nothing is saved; `{ error: "The photo must be at most 5 MB" }` |
| Unmocked | Back photo too large | Back photo of 5 MB + 1 byte | 413 | Nothing is saved; `{ error: "The photo must be at most 5 MB" }` |
| Unmocked | Classification not configured | Valid front and back JPEGs, no API key | 503 | Nothing is saved; `{ error: "Photo classification is not available right now" }` |
| Mocked | Uploads, classifies and saves the item with both photos | Classifier returns a denim jacket, storage accepts | 201 | Both photos go to the classifier in one call and are stored under `clothing/<userId>/` with different keys; the item is saved with both keys; response has the item and links for both photos |
| Mocked | Uploaded item appears in the closet | PNG front and WebP back photo, then `GET /clothing` | 201, 200 | Each photo keeps its own type; the closet lists the new item with both links |
| Mocked | Size limit is per photo | Two 4 MB photos (over 5 MB together) | 201 | The item is saved: the limit applies to each photo, not the whole request |
| Mocked | Photo is not clothing | Classifier rejects the front photo | 422 | Neither photo is stored and nothing is saved; `{ error: "The photo does not show a clothing item" }` |
| Mocked | Classifier unavailable | Classifier is rate limited or down | 503 | Neither photo is stored and nothing is saved; `{ error: "Photo classification is not available right now" }` |
| Mocked | Storage not configured | No storage settings | 503 | The classifier is not called (no API cost) and nothing is saved; `{ error: "File storage is not available" }` |
| Mocked | Front photo upload fails | Storage rejects the front upload | 500 | Nothing is saved, and clean-up is attempted for both photo keys; `{ error: "Internal server error" }` |
| Mocked | Back photo upload fails and the front photo is removed | Front upload succeeds, back upload fails | 500 | The front photo is deleted again and nothing is saved; `{ error: "Internal server error" }` |
| Mocked | Database error removes both stored photos | `ClothingItem.create` throws after both uploads | 500 | Both stored photos are deleted again; `{ error: "Internal server error" }` |
| Mocked | Clean-up failure is logged, not reported | `ClothingItem.create` and `deleteFile` throw | 500 | Each clean-up failure is only logged; the original database error is reported as `{ error: "Internal server error" }` |
| Mocked | Failing to sign the links does not remove the saved item | Item is saved, but signing the photo links fails | 201 | The item and both photos are kept; the response has `imageUrl` and `backImageUrl` null |

**GET /clothing** (`?category=` and `?clean=` filters)

| **Group** | **Test** | **Input** | **Status** | **Expected behavior and output** |
| --------- | -------- | --------- | ---------- | -------------------------------- |
| Unmocked | Missing token | No Authorization header | 401 | `{ error: "Missing token" }` |
| Unmocked | Empty closet | User with no items | 200 | `{ items: [] }` |
| Unmocked | Returns only own items, newest first | Two own items, one from another user | 200 | Only the user's items, newest first, without internal fields |
| Unmocked | Item without a back photo | Item added before back photos existed | 200 | The item still loads, with `backImageUrl: null` |
| Unmocked | Leaves out archived items | One active, one archived item | 200 | Only the active item |
| Unmocked | Filters by category | `?category=top` | 200 | Only tops |
| Unmocked | Filters by clean status | `?clean=false` | 200 | Only items that are not clean |
| Unmocked | Invalid category filter | `?category=hats` | 400 | Error listing the valid categories |
| Unmocked | Invalid clean filter | `?clean=maybe` | 400 | `{ error: "clean must be true or false" }` |
| Mocked | Closet loads without photo links when storage fails | Storage can't sign a download link | 200 | The closet still loads; the item has `imageUrl: null` |
| Mocked | Database error | `ClothingItem.find` throws | 500 | The error is handled and logged; `{ error: "Internal server error" }` |

**GET /clothing/:id**

| **Group** | **Test** | **Input** | **Status** | **Expected behavior and output** |
| --------- | -------- | --------- | ---------- | -------------------------------- |
| Unmocked | Own item | Id of the user's item | 200 | The item's details |
| Unmocked | Archived item | Id of the user's archived item | 200 | The item, marked as archived |
| Unmocked | Another user's item | Id of another user's item | 404 | The item is not revealed; `{ error: "Clothing item not found" }` |
| Unmocked | Unknown item | Valid id that doesn't exist | 404 | `{ error: "Clothing item not found" }` |
| Unmocked | Invalid id | `not-an-id` | 400 | `{ error: "Invalid clothing item id" }` |
| Unmocked | Missing token | No Authorization header | 401 | `{ error: "Missing token" }` |
| Mocked | Database error | `ClothingItem.findOne` throws | 500 | The error is handled and logged; `{ error: "Internal server error" }` |

**PATCH /clothing/:id** (JSON body with any of `name`, `category`, `color`, `style`, `tags`, `isClean`)

| **Group** | **Test** | **Input** | **Status** | **Expected behavior and output** |
| --------- | -------- | --------- | ---------- | -------------------------------- |
| Unmocked | Valid update | New name, category, tags (with spaces and a duplicate), clean status | 200 | Item is updated; tags are trimmed and de-duplicated |
| Unmocked | Partial update of color and style | New color and style only | 200 | Only those fields change |
| Unmocked | Cannot change the photos | Body that sets a photo key | 400 | Item unchanged; `{ error: "Unknown field: backImageKey" }` |
| Unmocked | Empty body | `{}` | 400 | Item unchanged; error asking for at least one field |
| Unmocked | Unknown field | `{ owner: <other user> }` | 400 | Item unchanged; `{ error: "Unknown field: owner" }` |
| Unmocked | Invalid value (10 cases) | Invalid value for each field, or a non-object body | 400 | Item unchanged; error describing the field |
| Unmocked | Malformed JSON | `{"name": ` | 400 | JSON error |
| Unmocked | Archived item | Id of an archived item | 409 | Item unchanged; `{ error: "Clothing item is archived and can no longer be edited" }` |
| Unmocked | Another user's item | Id of another user's item | 404 | The other user's item is unchanged |
| Unmocked | Invalid id | `123` | 400 | `{ error: "Invalid clothing item id" }` |
| Unmocked | Missing token | No Authorization header | 401 | `{ error: "Missing token" }` |
| Mocked | Database error while saving | `ClothingItem.findOneAndUpdate` throws | 500 | Item unchanged; `{ error: "Internal server error" }` |
| Mocked | Database error while checking for an archived item | Archived item; `ClothingItem.exists` throws | 500 | Item unchanged; `{ error: "Internal server error" }` |

**DELETE /clothing/:id** (archives the item: it leaves the closet, but past outfits still show it)

| **Group** | **Test** | **Input** | **Status** | **Expected behavior and output** |
| --------- | -------- | --------- | ---------- | -------------------------------- |
| Unmocked | Own item used in an outfit | Id of the user's item that is in an outfit | 204 | Item is archived; it leaves the closet but the outfit still shows it; empty body |
| Unmocked | Archiving keeps both photos | Id of an item with a front and a back photo | 204 | Item is archived and keeps both photo keys, since past outfits still show it; empty body |
| Unmocked | Already archived item | Id of an archived item | 404 | Nothing changes; `{ error: "Clothing item not found" }` |
| Unmocked | Another user's item | Id of another user's item | 404 | The other user's item is not archived |
| Unmocked | Invalid id | `not-an-id` | 400 | `{ error: "Invalid clothing item id" }` |
| Unmocked | Missing token | No Authorization header | 401 | `{ error: "Missing token" }` |
| Mocked | Database error | `ClothingItem.findOneAndUpdate` throws | 500 | Item is not archived; `{ error: "Internal server error" }` |

#### 2.1.2. Commit Hash Where Tests Run

`228176263ed8193debda2535b0ea3dec812cf229`

#### 2.1.3. Explanation on How to Run the Tests

The tests need **Node.js 22** and npm 10. They do not need a `.env` file, a MongoDB installation or any API keys: they start an in-memory MongoDB server and never call the Claude API, OpenWeather, Azure Blob Storage or Google. The first run downloads a MongoDB binary, so it needs an internet connection.

1. **Clone the repository**:

   ```
   git clone https://github.com/evannawfal/fabricate.git
   cd fabricate
   git checkout 228176263ed8193debda2535b0ea3dec812cf229
   ```

2. **Install the back-end dependencies**:

   ```
   cd backend
   npm ci
   ```

3. **Run the interface tests** with the course script from the repository root (Linux, macOS or WSL). It runs the mocked tests, the tests without mocks, and both combined, each with a coverage report (saved in `backend/coverage/mock`, `backend/coverage/no-mock` and `backend/coverage/interface`):

   ```
   ./scripts/run-backend-interface-tests.sh
   ```

   Or run each set directly from `backend/` (this also works in Windows PowerShell):

   ```
   npm test -- tests/no-mock/      # without mocks
   npm test -- tests/mock/         # with mocks
   npm test -- tests/mock/ tests/no-mock/   # both combined
   npm test                        # every back-end test, including the unit tests in tests/unit
   ```

   Coverage is always collected for every file in `backend/src` (`collectCoverageFrom` in [`backend/jest.config.js`](https://github.com/evannawfal/fabricate/blob/228176263ed8193debda2535b0ea3dec812cf229/backend/jest.config.js)) and printed as a per-file table.

### 2.2. GitHub Actions Configuration Location

`.github/workflows/backend.yml`

The **Backend tests** job runs on every pull request and every push to `main`. It installs the dependencies, type-checks and builds the back-end, then runs `npm test`, which runs every test in `backend/tests` (mock, no-mock, unit and NFR). The coverage report is uploaded as the `backend-coverage` artifact of each run. The job is a required check before a pull request can be merged into `main`.

### 2.3. Jest Coverage Report Screenshots With Mocks

`npm test -- tests/mock/` (130 tests, all passing):

![Jest coverage with mocks](images/coverage-mock.png)

The mocked tests focus on error handling (failing classifiers, the outfit generator, the store search, storage and database calls) and on the parts that depend on the external services, so their coverage is low on its own.

### 2.4. Jest Coverage Report Screenshots Without Mocks

`npm test -- tests/no-mock/` (252 tests, all passing):

![Jest coverage without mocks](images/coverage-no-mock.png)

Without mocks, the controllers miss the parts that only run once an external service is configured or has answered: `controllers/clothing.ts` (50-77) after the photos are classified and (155-193) when a garment model is generated, `controllers/outfits.ts` (89-106) after the outfit generator is reached, `controllers/recommendations.ts` (41-47, 75, 78) after the store search returns items, `controllers/posts.ts` (38-56, 87-119) once a post photo is stored, `controllers/avatar.ts` after the avatar is generated, and `controllers/auth.ts` (35-56) after Google accepts the sign-in. The mocked tests cover these, along with the database errors the controllers handle (for example `controllers/clothing.ts` 219-220, `controllers/outfits.ts` 162 and `controllers/posts.ts` 190-191).

### 2.5. Jest Coverage Report Screenshots With and Without Mocks Combined

`npm test -- tests/mock/ tests/no-mock/` (382 tests, all passing):

![Jest coverage with and without mocks combined](images/coverage-interface.png)

**Clothing component:** when both sets run, every file of the Clothing component has 100% statement, branch, function and line coverage: `routes/clothing.ts`, `controllers/clothing.ts`, `validation/clothing.ts`, `models/clothingItem.ts`, `services/clothingImages.ts` and `services/storageKeys.ts`, apart from `services/garmentMesh.ts` 30-33 (an unreadable reference points file), which `tests/unit/garmentMesh.test.ts` covers. Every route, model (except `models/user.ts`, below) and validation file, and the auth, avatar, clothing, friends, friend request, outfits and recommendations controllers, are at 100%; the posts controller is at 100% apart from one branch explained below.

The rest of the combined report is below 100% mostly because the interface tests replace three kinds of code with stand-ins. The adapters for external services (`services/classifier.ts`, `outfitGenerator.ts`, `weather.ts`, `catalog.ts` and `storage.ts`) would call paid or rate-limited APIs. The avatar mesh generator (`avatar/partsMeshGenerator.ts` and `partsSdf.ts`) takes seconds per mesh. The garment model pipeline (`garment/imgToGlb/processGarment.ts` and `applySolidColor.ts`) runs a background-removal model. All three are tested directly in `backend/tests/unit`: the adapters with mocked SDK clients, the mesh generator with real meshes, and the garment pipeline with the real base meshes and a stand-in for the background-removal model. `garment/imgToGlb/inspectMeshes.ts` is a script run by hand to inspect the 3D models; the server never loads it, so it is left out of coverage in `jest.config.js`. `avatar/exportAvatar.ts` is also left out, although the avatar controller calls it; the avatar interface tests replace it with a stand-in. Running every back-end test (`npm test`, 575 tests, all passing) gives:

![Jest coverage of every back-end test](images/coverage-all.png)

**Why some files are below 100% when every test runs:**

| **File (uncovered lines)** | **Reason** |
| -------------------------- | ---------- |
| `src/index.ts` (7-28) | The server entry point: it connects to the production MongoDB and starts listening. The tests build the same Express app with `createApp()` from `src/app.ts` and an in-memory database instead, so this file only runs when the server is started. |
| `config/env.ts` (6, 22) | Start-up checks that stop the server when a required environment variable is missing or `PORT` is invalid. They run once when the module loads, before any test can change the environment. |
| `services/classifier.ts` (211), `services/storage.ts` (103) | The lines that create the real Claude and Azure SDK clients from the production credentials. Running them in a test would need real credentials. |
| `services/avatarStorage.ts` (branch on 17) | The default value of the optional `storage` parameter. The tests always pass a stand-in so they never contact Azure. |
| `services/garmentMesh.ts` (branch on 16) | `MESHES_CATEGORIES[meshType]` is typed as possibly undefined (`noUncheckedIndexedAccess`), so the check is needed to compile, but every mesh type the service picks is in `MESHES_CATEGORIES`; `tests/unit/garmentMesh.test.ts` ("Only picks meshes that exist") checks this. |
| `middleware/middleware.ts` (45) | `getUserId()` throws if a handler is mounted without `requireAuth`. Every route is mounted behind `requireAuth`, so a request can't reach it; it turns a routing mistake into a clear error instead of an undefined user id in a database query. |
| `controllers/users.ts` (branch on 10) | The fallback for a profile with no email. Every account is created from a Google sign-in, which always includes an email. |
| `models/user.ts` (branch on 46) | `getFriendIds()` returns no friends for an account that no longer exists. No endpoint deletes accounts. |
| `controllers/rooms.ts` (branches on 38 and 88), `controllers/posts.ts` (branch on 78) | The "Unknown user" fallbacks for a room member or post author whose account no longer exists. No endpoint deletes accounts. Clothing items are archived, never deleted, so a room's board items always exist too. |
| `sockets/rooms.ts` (branches on 33, 34, 57 and 100) | Defensive handling of a malformed client message: an event sent without an acknowledgement callback or with a payload that isn't an object, a member whose account no longer exists, and a board item that disappears between two lines. The app always sends an object payload with an acknowledgement, no endpoint deletes accounts, and line 98 already rejects an update whose items aren't all found, so the fallback on line 100 is never needed. |
| `garment/imgToGlb/processGarment.ts` (branches on 66-69) | The `?? 0` and `?? 255` fallbacks for a missing colour channel. sharp's raw RGBA output always has all four channels for every pixel. |
| `garment/imgToGlb/processGarment.ts` (branch on 123) | Building a model with a back photo is reached by the interface tests ("Builds the model from the front and back photos"), but there the background-removal pipeline is replaced by a stand-in. The back photo's colour is computed there but not yet applied to the model (only the front colour is), so a unit test with a back photo would check nothing until it is. It is kept for future work that copies the full pattern onto the model. |
| `avatar/partsMeshGenerator.ts` (branches on 46-53, 76-109, 268-271, 315, 324) | Numerical guards in the mesh generator: a fallback for a zero-length gradient or a near-zero denominator, and default parameter values. A real body shape never produces these values, and every line still runs. |

In the interface tests alone, `middleware/errorHandler.ts` (26-27) is also uncovered: it passes an error to Express when a response has already started, which no current endpoint does (none streams its response). `tests/unit/errorHandler.test.ts` covers it.

---

## 3. Tests of Non-Functional Requirements

All three non-functional requirements in `Requirements_and_Design.md` are tested automatically.

- [Room update latency](Requirements_and_Design.md#nfr1) and [closet analysis time](Requirements_and_Design.md#nfr3) are tested in `backend/tests/nfr/`. Run them with `scripts/run-backend-nfr-tests.sh` (or `.ps1`); CI also runs them on every pull request as part of `npm test`.
- [Clothing upload time](Requirements_and_Design.md#nfr2) is tested in the app, in `frontend/app/src/androidTest/java/com/example/cpen321application/nfr/`. Run it with `scripts/run-frontend-nfr-tests.sh` (or `.ps1`), and sign in to the app on the emulator when the script asks. It runs in the app, not in the back-end tests, because the requirement is about how long the user waits: that includes the app preparing the photos, the network, storage and the real AI classifier, none of which a back-end test with a test database and a mocked classifier would measure. It isn't run in CI, since it needs a signed-in emulator and calls the paid classifier.

### 3.1. Test Locations in Git

| **Non-Functional Requirement** | **Location in Git** |
| ------------------------------ | ------------------- |
| Room updates reach members within 1 second | [`backend/tests/nfr/roomUpdateLatency.test.ts`](https://github.com/evannawfal/fabricate/blob/228176263ed8193debda2535b0ea3dec812cf229/backend/tests/nfr/roomUpdateLatency.test.ts) |
| Closet gap analysis finishes within 2 seconds for 500 items | [`backend/tests/nfr/closetAnalysisTime.test.ts`](https://github.com/evannawfal/fabricate/blob/228176263ed8193debda2535b0ea3dec812cf229/backend/tests/nfr/closetAnalysisTime.test.ts) |
| Clothing upload finishes within 10 seconds for photos up to 5 MB | [`frontend/app/src/androidTest/java/com/example/cpen321application/nfr/ClothingUploadTimeTest.kt`](https://github.com/evannawfal/fabricate/blob/228176263ed8193debda2535b0ea3dec812cf229/frontend/app/src/androidTest/java/com/example/cpen321application/nfr/ClothingUploadTimeTest.kt) |

### 3.2. Test Verification and Logs

- **Room updates reach members within 1 second**
  - **Verification:** The test starts the back-end with its Socket.IO server and a test MongoDB database, and connects two room members as separate Socket.IO clients over WebSocket, as the app does. One member sends 50 chat messages, then 50 outfit board changes, one at a time. Each update is timed from when it's sent until the other member receives it, so the database write after the broadcast isn't counted. The test fails if fewer than 95% of the messages, or of the outfit updates, arrive within 1 second, and logs the 95th percentile, slowest and mean times for each. Both clients run on the same machine as the server, so this measures the back-end's share of the delay, not the mobile network.
  - **Log Output**
    ```
    Room update latency, 50 of each update:
    Chat messages: 50/50 within 1000 ms, p95 4.3 ms, max 8.0 ms, mean 2.4 ms
    Outfit updates: 50/50 within 1000 ms, p95 8.0 ms, max 10.3 ms, mean 3.9 ms
    ```

- **Closet gap analysis finishes within 2 seconds for 500 items**
  - **Verification:** The test seeds a 500-item closet in a test MongoDB database. The closet has every category, colour and style, so the analysis checks every occasion, and counts the new outfits each item it could suggest would make with all 500 items. Each run times what the Recommendation Engine does for a request: it loads the closet with one indexed query and finds the gaps in memory. The test does 10 runs, including the first one before Node has warmed up, and fails if any run takes 2 seconds or longer. It logs the slowest and mean times and every run.
  - **Log Output**
    ```
    Closet analysis of 500 items over 10 runs (limit 2000 ms): max 21.1 ms, mean 9.1 ms, runs [21.1, 9.6, 8.6, 7.5, 7.1, 7.6, 8.0, 6.9, 7.3, 7.1] ms, 0 gap(s) found
    ```

- **Clothing upload finishes within 10 seconds for photos up to 5 MB**
  - **Verification:** The test runs in the app on the emulator, signed in as the tester, against the deployed back-end and its real AI classifier. It makes three photos of the test T-shirt (`shirt.jpg`) at a phone camera's 12-megapixel size, saved as JPEGs of about 0.5 MB, 2 MB and just under the back-end's 5 MB limit per photo; faint noise stands in for camera detail so the files reach those sizes. Each photo is uploaded 5 times as both the front and the back photo. Each upload is timed from when the user has picked both photos until the new item comes back from the back-end, ready to be shown first in the closet: the app reads, scales and re-encodes both photos (as it does for every upload), then `POST /clothing` stores them and classifies the item. The test fails if any upload takes longer than 10 seconds, and logs the slowest and mean times and every run for each size. It deletes every item it added. Run from the emulator, this includes the network between the emulator and the server.
  - **Log Output** (from `adb logcat -s ClothingUploadTime`)
    ```
    Clothing upload time, 5 uploads per photo size (limit 10000 ms):
    0.5 MB photo: max 4502 ms, mean 3374 ms, runs [4502, 3284, 3026, 3027, 3035] ms
    1.9 MB photo: max 3347 ms, mean 3082 ms, runs [2996, 2962, 3347, 2989, 3118] ms
    4.8 MB photo: max 2980 ms, mean 2724 ms, runs [2980, 2526, 2775, 2647, 2692] ms
    ```

---

## 4. Front-end Test Specification

### 4.1. Location in Git of Front-end Test Suite:

`frontend/app/src/androidTest/java/com/example/cpen321application/e2e/`

The Add Clothing Items use case is tested by [`UploadClothingTest.kt`](https://github.com/evannawfal/fabricate/blob/228176263ed8193debda2535b0ea3dec812cf229/frontend/app/src/androidTest/java/com/example/cpen321application/e2e/UploadClothingTest.kt) in this folder. Run it, with the rest of the end-to-end tests, with `scripts/run-frontend-e2e-tests.sh` (or `.ps1`), and sign in to the app on the emulator when the script asks.

The test opens the app's main screen, signed in as the tester, and talks to the real deployed back-end and its photo classifier; nothing is mocked. The system photo picker is a separate app, so it is driven with UI Automator. Each scenario is its own test, so they don't depend on each other or on what is already in the tester's closet:

- Before each test, it reads the tester's closet from the back-end (`GET /clothing`) and copies the photo it will pick from its test assets into the emulator's photo library: `shirt.jpg` (a black T-shirt) or `mug.jpg` (a coffee mug, not clothing). Being the newest photo, it is the first one in the photo picker. The same photo is picked for the front and the back: a plain T-shirt looks the same from behind.
- Newer versions of the photo picker only select a photo until "Done" is tapped, so the test taps "Done" when the picker shows it, then waits for the app to be back on screen.
- "The closet is unchanged" means the back-end has no new items and the first card on screen is the same item as before (or the screen still shows "Your closet is empty"). Counting cards on screen would only count the ones that fit on it.
- After each test, it deletes the photo from the photo library and any item it added from the tester's closet.

The test finds item cards, their photos and the loading indicator by the test tags `closet_item`, `closet_item_image` and `upload_progress`.

The other five Manage Closet use cases are tested by [`BrowseClosetTest.kt`](https://github.com/evannawfal/fabricate/blob/main/frontend/app/src/androidTest/java/com/example/cpen321application/e2e/BrowseClosetTest.kt), [`EditItemTest.kt`](https://github.com/evannawfal/fabricate/blob/main/frontend/app/src/androidTest/java/com/example/cpen321application/e2e/EditItemTest.kt), [`RemoveItemTest.kt`](https://github.com/evannawfal/fabricate/blob/main/frontend/app/src/androidTest/java/com/example/cpen321application/e2e/RemoveItemTest.kt), [`AddToWashBinTest.kt`](https://github.com/evannawfal/fabricate/blob/main/frontend/app/src/androidTest/java/com/example/cpen321application/e2e/AddToWashBinTest.kt) and [`RemoveFromWashBinTest.kt`](https://github.com/evannawfal/fabricate/blob/main/frontend/app/src/androidTest/java/com/example/cpen321application/e2e/RemoveFromWashBinTest.kt) in the same folder, run by the same script, against the deployed back-end. These use cases are minor, so they have no formal specification in Requirements_and_Design.md; their scenarios in 4.2 are written from their description in section 3.4 and what the app does. The tests share the helpers in [`androidTest/.../support/`](https://github.com/evannawfal/fabricate/tree/main/frontend/app/src/androidTest/java/com/example/cpen321application/support), which is outside the `e2e` folder so the script doesn't run it as a test. Each scenario is its own test:

- Before each test, it adds the clothes it needs to the tester's closet through the back-end: `shirt.jpg` is uploaded as the front and back photos, then the item is renamed and recategorized, for example to "E2E Browse Tee" (a top) and "E2E Browse Jeans" (a bottom). Only then does it open the app, so the closet the app loads has them as its newest items.
- `RemoveItemTest` also saves an outfit of its two items, "E2E Remove Outfit", and `RemoveFromWashBinTest` moves its two items to the wash bin, both through the back-end.
- For the failures where an item was removed on the tester's other device, the test removes it through the back-end (`DELETE /clothing/:id`) while its details are open in the app.
- For the failures without a connection, the test turns off the emulator's Wi-Fi and mobile data and waits until the back-end can't be reached. When it turns them back on, Wi-Fi comes back first: if mobile data came back with it, the emulator would connect over mobile data and then switch to Wi-Fi a few seconds later, dropping the app's connections.
- After each test, it turns the network back on if it was off, and deletes the clothes and outfits it added. The tester's own clothes and outfits are never changed.
- Two failures need the tester's closet to be in a certain state, and are skipped otherwise: Browse Items 4a needs a category the closet has no items in, and Remove Items from Wash Bin 2a needs a category with nothing in the wash bin. A new account, like the TAs' testing accounts, has both.

The tests find closet cards and their wash bin badges by the test tags `closet_item` and `wash_bin_badge`, the edit dialog's fields by `edit-name`, `edit-color` and `edit-style`, and saved outfits and their items by `outfit_card` and `outfit_item_choice`.

The Generate Daily Outfit use case is tested by [`GenerateOutfitTest.kt`](https://github.com/evannawfal/fabricate/blob/228176263ed8193debda2535b0ea3dec812cf229/frontend/app/src/androidTest/java/com/example/cpen321application/e2e/GenerateOutfitTest.kt) in the same folder, run by the same script. It also runs against the deployed back-end, with its real outfit generator (Claude) and weather service. Each scenario is its own test:

- Before each test, it grants the app approximate location access and gives the emulator a fixed location (UBC) through a test GPS provider, since the emulator has no location of its own and the weather is looked up for it.
- Each test adds the clothes it needs to the tester's closet through the back-end: `shirt.jpg` is uploaded as the front and back photos, then the item is renamed and recategorized to "E2E Test Tee" (a top) or "E2E Test Jeans" (a bottom). This way the test has a top and a bottom whatever the classifier makes of the photo.
- For failure 1a, the test marks every clean bottom in the tester's closet as dirty with `PATCH /clothing/:id`, the same request the app's wash bin sends.
- After each test, it removes the test location, marks those bottoms clean again, and deletes the clothes and any outfit it added.

The test finds the outfit screens' elements by the test tags `generate_outfit_button`, `occasion_<occasion>`, `generating_outfit`, `generated_outfit_name`, `generated_outfit_weather`, `generated_outfit_item`, `generated_outfit_error`, `save_generated_outfit`, `regenerate_outfit` and `outfit_card`.

The Save Outfits and Browse Past Outfits use cases are tested by [`SaveOutfitTest.kt`](https://github.com/evannawfal/fabricate/blob/main/frontend/app/src/androidTest/java/com/example/cpen321application/e2e/SaveOutfitTest.kt) and [`BrowseOutfitsTest.kt`](https://github.com/evannawfal/fabricate/blob/main/frontend/app/src/androidTest/java/com/example/cpen321application/e2e/BrowseOutfitsTest.kt) in the same folder, run by the same script, against the deployed back-end. Like the Manage Closet use cases, they are minor, so their scenarios in 4.2 are written from section 3.4 and what the app does, and they use the same shared helpers. Each scenario is its own test:

- Before each test, it adds the clothes it needs through the back-end and only then opens the app: "E2E Save Tee" and "E2E Save Jeans" for `SaveOutfitTest`; "E2E Outfit Tee", "E2E Outfit Jeans" and "E2E Outfit Shorts" for `BrowseOutfitsTest`, which also saves an outfit "E2E Past Outfit" of the tee and the jeans, so it is the tester's newest outfit.
- Saving a generated outfit uses the real outfit generator, with the same fixed location (UBC) as the Generate Daily Outfit test.
- For the failure where the outfit was deleted on the tester's other device, the test deletes it through the back-end (`DELETE /outfits/:id`) while it is open in the app. The failures without a connection turn the emulator's network off and on, as for Manage Closet.
- After each test, it turns the network back on if it was off, removes the test location, and deletes the clothes and outfits it added.

The tests find the outfit screens' elements by the test tags `create_outfit_button`, `outfit_name`, `outfit_item_choice`, `save_outfit_button` and `outfit_card`, and the generated outfit's by the tags listed above for Generate Daily Outfit.

The Create Outfits in a Room use case is tested by [`JoinRoomTest.kt`](https://github.com/evannawfal/fabricate/blob/228176263ed8193debda2535b0ea3dec812cf229/frontend/app/src/androidTest/java/com/example/cpen321application/e2e/JoinRoomTest.kt) in the same folder, against the deployed back-end. A room needs two people, so the test is User A, signed in on the emulator, and a team member is User B, signed in to the app on another device and following the steps below while the test runs. User A creates the room, so User A is its host: the shared outfit is built from User A's closet, and only User A can save it.

- Give the test User B's account email: run `ROOM_FRIEND_EMAIL=<User B's email> scripts/run-frontend-e2e-tests.sh` (in PowerShell, set `$env:ROOM_FRIEND_EMAIL` first). Without it the room test is skipped, so the other end-to-end tests can still run on their own.
- User B must already be User A's friend: send them a friend request from the Profile screen and have them accept it before the first run.
- Before the main scenario, the test adds "E2E Room Tee" (a top) and "E2E Room Jeans" (a bottom) to User A's closet. It creates a room called "E2E Test Room". The app can't delete rooms, so the room stays in both users' room lists until it expires 2 days later.
- For failure 1a, the test removes User B as a friend, then sends User B a new friend request, which User B accepts. It only runs when User B is User A's only friend, since any other friend would also have to accept a new request; otherwise it is skipped.
- To lose the connection (failures 3a and 4b), the test turns off the emulator's Wi-Fi and mobile data for one minute, then turns them back on.
- After each test, it turns the network back on, sends a friend request to any friend it removed and didn't get back (to accept before the next run), and deletes the items and any outfit it added.
- Each step where the test waits for User B is logged (`adb logcat -s JoinRoomTest`), and the test waits up to 3 minutes for each.

**Steps for User B**, in order:

1. If the test removes you as a friend (failure 1a), accept User A's new friend request on your Profile screen.
2. When User A's screen shows the new room, open the Rooms tab, open "E2E Test Room" (the first room) and send the message "Hi from User B".
3. Check that "Hi from User A" appears in the chat.
4. Check that "E2E Room Tee" appears on the shared outfit and that there is no "Save outfit" button, then tap the add button and add "E2E Room Jeans" from User A's closet.
5. Check that "E2E Room Tee" disappears from the shared outfit.
6. You'll see that User A left the room: their connection is being cut on purpose for one minute. Within that minute, send the message "Sent while you were away".
7. Wait for the message "Back online" to appear in the chat, then leave the room with the Back button. The test then checks that User A can keep using the room.

The test finds the rooms screens' elements by the test tags `create_room`, `room_item`, `room_name_field`, `friend_checkbox`, `chat_input`, `send_message`, `chat_message`, `add_board_item`, `closet_picker_item`, `board_item`, `save_room_outfit` and `reconnecting_banner`.

The other Friends and Social use cases are tested by [`AddFriendTest.kt`](https://github.com/evannawfal/fabricate/blob/main/frontend/app/src/androidTest/java/com/example/cpen321application/e2e/AddFriendTest.kt), [`RemoveFriendTest.kt`](https://github.com/evannawfal/fabricate/blob/main/frontend/app/src/androidTest/java/com/example/cpen321application/e2e/RemoveFriendTest.kt), [`PostOutfitTest.kt`](https://github.com/evannawfal/fabricate/blob/main/frontend/app/src/androidTest/java/com/example/cpen321application/e2e/PostOutfitTest.kt), [`LikePostTest.kt`](https://github.com/evannawfal/fabricate/blob/main/frontend/app/src/androidTest/java/com/example/cpen321application/e2e/LikePostTest.kt), [`CreateRoomTest.kt`](https://github.com/evannawfal/fabricate/blob/main/frontend/app/src/androidTest/java/com/example/cpen321application/e2e/CreateRoomTest.kt), [`OpenRoomTest.kt`](https://github.com/evannawfal/fabricate/blob/main/frontend/app/src/androidTest/java/com/example/cpen321application/e2e/OpenRoomTest.kt) (Join a Room), [`LeaveRoomTest.kt`](https://github.com/evannawfal/fabricate/blob/main/frontend/app/src/androidTest/java/com/example/cpen321application/e2e/LeaveRoomTest.kt) and [`BrowseRoomOutfitTest.kt`](https://github.com/evannawfal/fabricate/blob/main/frontend/app/src/androidTest/java/com/example/cpen321application/e2e/BrowseRoomOutfitTest.kt), in the same folder and against the deployed back-end. These use cases are minor, so their scenarios in 4.2 are written from section 3.4 and what the app does. Chatting in a room is part of Create Outfits in a Room and is tested by `JoinRoomTest.kt` above.

- **User B.** Some scenarios need a second person: accepting and declining friend requests, removing a friend (who then has to accept a new request), liking a friend's post, and browsing a room User B hosts. These tests use the same second tester as `JoinRoomTest.kt` (`ROOM_FRIEND_EMAIL`), log each step User B has to take (`adb logcat -s UserB`), and wait up to 3 minutes for it. Without `ROOM_FRIEND_EMAIL` they are skipped, and the other tests run with the tester alone. User B must be the tester's friend before the run, and each test leaves them friends again.
- **Steps for User B**, when the test logs them: accept User A's friend request (Profile > Friends > Requests); send User A a friend request, twice (the first is declined, the second accepted); share an outfit of the day with the caption "E2E post from User B", and later delete it; create a room called "E2E Room by User B" with User A and add one or two of your clothes to its shared outfit.
- The tests that only need any friend of the tester (keeping a friend, creating, joining and leaving a room) use the tester's first friend and are skipped if the tester has none.
- `PostOutfitTest` picks `shirt.jpg` in the system photo picker, like the Add Clothing Items test. After each test, the photo and any post the test shared are removed.
- `OpenRoomTest` and `LeaveRoomTest` create a room through the back-end before opening the app, and `CreateRoomTest` creates one in the app. The app can't delete rooms, so they stay in the tester's and the friend's room lists until they expire 2 days later.
- The failures without a connection turn the emulator's network off and on, as for Manage Closet.

The tests find the screens' elements by the test tags `friends_card`, `add_friend_email`, `friend_row`, `incoming_request`, `outgoing_request`, `confirm_remove_friend`, `create_post_button`, `post_caption_input`, `submit_post_button`, `social_post_card`, `like_post_button`, and the room tags listed above for Create Outfits in a Room.


### 4.2. Tests

- **Use Case: Add Clothing Items**

  **Main success scenario**
  1. The user opens the Closet tab and taps "Add clothing".
  2. The app asks whether to take a photo of the front of the item with the camera or choose one from the gallery.
  3. The user takes or chooses a photo of the front of a clothing item.
  4. The app asks the same for the back of the item, and the user takes or chooses a photo of the back.
  5. The app uploads both photos and shows a loading indicator while the item is classified.
  6. The app shows the new item at the top of the closet with its photo and name; its details show its front and back photos and the category, colour and style the app detected.

  **Failure scenarios**
  - 3a. In step 3 or 4, the user closes the camera or gallery without choosing a photo.
    - 3a1. The app asks again where the photo should come from.
    - 3a2. The user closes that too. The app returns to the Closet screen and the closet is unchanged.
  - 5a. The photos do not show a clothing item.
    - 5a1. The app shows the message "This photo doesn't show a clothing item. Try another photo." and the closet is unchanged.
  - 5b. The photos can't be uploaded or classified (no network, or the server is unavailable).
    - 5b1. The app shows the message "Couldn't add the item. Please try again." with a "Try again" button.
    - 5b2. The user taps "Try again" and the app repeats step 5.

  - **Expected Behaviors:**

    | **Scenario Steps** | **Test Case Steps** |
    | ------------------ | ------------------- |
    | 1. The user opens the Closet tab and taps "Add clothing". | Click "Closet" in the bottom navigation bar.<br>Check that the text "My Closet" is present on screen.<br>Click the button labelled "Add clothing". |
    | 2. The app asks whether to take a photo of the front of the item with the camera or choose one from the gallery. | Check that the text "Step 1 of 2: the front" and the options "Take photo" and "Choose from gallery" are present on screen. |
    | 3a. In step 3 or 4, the user closes the camera or gallery without choosing a photo. | `closingThePhotoPicker_leavesTheClosetUnchanged`: add `shirt.jpg` to the photo library, then do steps 1 and 2.<br>Click "Choose from gallery".<br>With UI Automator, wait for the photo picker to show the photo, then press the Back button. |
    | 3a1. The app asks again where the photo should come from. | With UI Automator, check that the app is back on screen.<br>Wait for the text "Step 1 of 2: the front" to be present on screen. |
    | 3a2. The user closes that too. The app returns to the Closet screen and the closet is unchanged. | Press the Back button.<br>Check that the text "Step 1 of 2: the front" is no longer present.<br>Check that the loading indicator (tagged `upload_progress`) is not present.<br>Check that the text "My Closet" and the button labelled "Add clothing" are present on screen.<br>Check that the closet is unchanged. |
    | 5a. The photos do not show a clothing item. | `photoThatIsNotClothing_showsAMessageAndAddsNothing`: add `mug.jpg` to the photo library, then do steps 1 and 2.<br>Click "Choose from gallery" and, with UI Automator, select the first photo in the photo picker (`mug.jpg`), tapping "Done" if the picker shows it.<br>Wait for the text "Step 2 of 2: the back", click "Choose from gallery" and select `mug.jpg` again the same way. |
    | 5a1. The app shows the message "This photo doesn't show a clothing item. Try another photo." and the closet is unchanged. | Wait up to 30 seconds for the text "This photo doesn't show a clothing item. Try another photo." to be present on screen.<br>Check that there is no "Try again" button.<br>Click "OK".<br>Check that the closet is unchanged. |
    | 3. The user takes or chooses a photo of the front of a clothing item. | `choosingAClothingPhoto_addsTheItemFirstWithItsDetectedDetails`: add `shirt.jpg` to the photo library, then do steps 1 and 2.<br>Click "Choose from gallery".<br>With UI Automator, select the first photo in the photo picker (`shirt.jpg`), tapping "Done" if the picker shows it. |
    | 4. The app asks the same for the back of the item, and the user takes or chooses a photo of the back. | Wait for the text "Step 2 of 2: the back" to be present on screen.<br>Click "Choose from gallery" and select `shirt.jpg` again the same way. |
    | 5. The app uploads both photos and shows a loading indicator while the item is classified. | Wait up to 10 seconds for the loading indicator (tagged `upload_progress`), and check that it is displayed.<br>Wait up to 30 seconds for it to disappear. |
    | 6. The app shows the new item at the top of the closet with its photo and name; its details show its front and back photos and the category, colour and style the app detected. | Check that the back-end has exactly one new item, that its category is "top" and that it has a front and a back photo.<br>Check that the first card (tagged `closet_item`) shows the new item's name and contains its photo (tagged `closet_item_image`).<br>Click the first card.<br>Check that the text "Added to your closet" is present, and that the details show "Tops" and the colour and style the back-end detected.<br>Click "Back" and check that the text "My Closet" is present on screen. |
    | 5b. The photos can't be uploaded or classified. | Not automated: it needs the back-end to fail on purpose, and the front-end end-to-end tests use the real back-end with no mocking. The back-end side of this failure is covered by the mocked `POST /clothing` tests ("Classifier unavailable", "Front photo upload fails"), and the app's "Try again" flow by `AddClothingTest.kt` (`failedUpload_canBeTriedAgainWithTheSamePhoto`), which runs the Closet screen with a fake back-end. |

  - **Test Logs:**
    ```
    > Task :app:connectedDebugAndroidTest
    Starting 5 tests on Pixel_9(AVD) - 16
    Pixel_9(AVD) - 16 Tests 2/5 completed. (0 skipped) (0 failed)
    Pixel_9(AVD) - 16 Tests 3/5 completed. (0 skipped) (0 failed)
    Finished 5 tests on Pixel_9(AVD) - 16
    BUILD SUCCESSFUL in 40s

    com.example.cpen321application.e2e.UploadClothingTest (Pixel 9 emulator, API 36, deployed back-end):
      photoThatIsNotClothing_showsAMessageAndAddsNothing                PASSED (10.29 s)
      choosingAClothingPhoto_addsTheItemFirstWithItsDetectedDetails     PASSED (8.88 s)
      closingThePhotoPicker_leavesTheClosetUnchanged                    PASSED (5.88 s)
    ```

- **Use Case: Browse Items**

  **Main success scenario**
  1. The user opens the Closet tab.
  2. The app shows the user's clothing items, newest first, with a category filter (All, Tops, Bottoms, Outerwear, Dresses, Shoes and Accessories).
  3. The user selects a category.
  4. The app shows only the items of that category. Selecting "All" shows every item again.

  **Failure scenarios**
  - 2a. The closet can't be loaded (no network, or the server is unavailable).
    - 2a1. The app shows "Couldn't load your closet" with the reason, for example "Couldn't reach the server. Check your connection and try again.", and a "Try again" button.
    - 2a2. The user taps "Try again" and the app repeats step 2.
  - 4a. The user has no items in the selected category.
    - 4a1. The app shows "No (category) yet" and "Try another category."

  - **Expected Behaviors:**

    | **Scenario Steps** | **Test Case Steps** |
    | ------------------ | ------------------- |
    | 1. The user opens the Closet tab. | `closet_showsNewestItemsFirstAndFiltersThemByCategory`: add "E2E Browse Tee" (a top), then "E2E Browse Jeans" (a bottom), to the tester's closet.<br>Open the app, wait for the text "My Closet", and click "Closet" in the bottom navigation bar. |
    | 2. The app shows the user's clothing items, newest first, with a category filter (All, Tops, Bottoms, Outerwear, Dresses, Shoes and Accessories). | Wait up to 10 seconds for a card (tagged `closet_item`) named "E2E Browse Jeans".<br>Check that the first two cards are "E2E Browse Jeans" and "E2E Browse Tee".<br>Check that the filters "All", "Tops" and "Bottoms" are displayed. |
    | 3. The user selects a category. | Click "Tops". |
    | 4. The app shows only the items of that category. Selecting "All" shows every item again. | Check that the first card is "E2E Browse Tee" and that no card is "E2E Browse Jeans".<br>Click "Bottoms", and check that the first card is "E2E Browse Jeans" and that no card is "E2E Browse Tee".<br>Click "All", and check that the first two cards are "E2E Browse Jeans" and "E2E Browse Tee" again. |
    | 2a. The closet can't be loaded (no network, or the server is unavailable). | `closetThatCantLoad_canBeLoadedAgainOnceOnline`: add the same two items, then turn off the emulator's Wi-Fi and mobile data and wait until the back-end can't be reached.<br>Do step 1. |
    | 2a1. The app shows "Couldn't load your closet" with the reason, for example "Couldn't reach the server. Check your connection and try again.", and a "Try again" button. | Wait up to 10 seconds for the text "Couldn't load your closet", and check that "Couldn't reach the server. Check your connection and try again." is displayed. |
    | 2a2. The user taps "Try again" and the app repeats step 2. | Turn the Wi-Fi and mobile data back on, and wait until the back-end can be reached.<br>Click "Try again".<br>Wait up to 10 seconds for the card "E2E Browse Jeans", and check that the first two cards are "E2E Browse Jeans" and "E2E Browse Tee". |
    | 4a. The user has no items in the selected category. | `categoryWithNoItems_saysSoAndSuggestsAnother`: add the same two items, then find a category with no items in the tester's closet (the test is skipped if there is none).<br>Do steps 1 and 2, then scroll the filter to that category and click it. |
    | 4a1. The app shows "No (category) yet" and "Try another category." | Check that "No (category) yet" (for example "No shoes yet") and "Try another category." are displayed, and that there are no cards. |

  - **Test Logs:** see the [Manage Closet test logs](#manage-closet-test-logs) after Remove Items from Wash Bin.

- **Use Case: Edit Items**

  **Main success scenario**
  1. The user opens an item in their closet.
  2. The app shows the item's details: its photos, type, colour and style.
  3. The user taps "Edit details".
  4. The app shows the item's name, type, colour and style in a dialog.
  5. The user changes them and taps "Save".
  6. The app shows the new details, on the item's details and on its card in the closet.

  **Failure scenarios**
  - 5a. The user leaves the name, colour or style empty.
    - 5a1. The app disables "Save" until every field is filled in.
  - 5b. The user taps "Cancel".
    - 5b1. The dialog closes and the item is unchanged.
  - 6a. The item was removed in the meantime, for example on the user's other device.
    - 6a1. The dialog stays open with the message "This item was removed and can no longer be edited."

  - **Expected Behaviors:**

    | **Scenario Steps** | **Test Case Steps** |
    | ------------------ | ------------------- |
    | 1. The user opens an item in their closet. | Each test adds "E2E Edit Tee" (a black, casual top) to the tester's closet.<br>Open the app, wait for the card (tagged `closet_item`) named "E2E Edit Tee", and click it. |
    | 2. The app shows the item's details: its photos, type, colour and style. | Check that "E2E Edit Tee", "Tops", "Black" and "Casual" are displayed. |
    | 3. The user taps "Edit details". | Scroll to the button labelled "Edit details" and click it. |
    | 4. The app shows the item's name, type, colour and style in a dialog. | Check that the text "Edit item" is displayed, that the fields tagged `edit-name`, `edit-color` and `edit-style` show "E2E Edit Tee", "black" and "casual", and that the button labelled "Save" is enabled. |
    | 5. The user changes them and taps "Save". | `savingNewDetails_showsThemOnTheItemAndInTheCloset`: replace the name with "E2E Edited Trousers", click "Bottoms", replace the colour with "navy" and the style with "formal", and click "Save". |
    | 6. The app shows the new details, on the item's details and on its card in the closet. | Wait for the dialog to close.<br>Check that "E2E Edited Trousers", "Bottoms", "Navy" and "Formal" are displayed.<br>Check that the back-end has the item with that name, the category "bottom", the colour "navy" and the style "formal".<br>Click "Back", and check that the card "E2E Edited Trousers" is displayed. |
    | 5a. The user leaves the name, colour or style empty. | `emptyField_cantBeSaved`: clear the name field. |
    | 5a1. The app disables "Save" until every field is filled in. | Check that "Save" is disabled.<br>Type "E2E Edited Trousers" in the name field and clear the style field, and check that "Save" is still disabled.<br>Click "Cancel", and check that the back-end still has the item's old name. |
    | 5b. The user taps "Cancel". | `cancelling_leavesTheItemUnchanged`: replace the name with "E2E Edited Trousers", and click "Cancel". |
    | 5b1. The dialog closes and the item is unchanged. | Wait for the dialog to close.<br>Check that "E2E Edit Tee", "Tops", "Black" and "Casual" are still displayed, and that the back-end still has the item's old name. |
    | 6a. The item was removed in the meantime, for example on the user's other device. | `itemRemovedOnAnotherDevice_cantBeSaved`: after step 4, remove the item through the back-end, as the tester's other device would.<br>Replace the name with "E2E Edited Trousers", and click "Save". |
    | 6a1. The dialog stays open with the message "This item was removed and can no longer be edited." | Wait up to 10 seconds for the text "This item was removed and can no longer be edited.", and check that "Edit item" is still displayed.<br>Click "Cancel" and wait for the dialog to close. |

  - **Test Logs:** see the [Manage Closet test logs](#manage-closet-test-logs) after Remove Items from Wash Bin.

- **Use Case: Remove Items**

  **Main success scenario**
  1. The user opens an item in their closet.
  2. The user taps "Delete item".
  3. The app asks "Delete (item's name)?", explaining "It will be removed from your closet."
  4. The user taps "Delete".
  5. The app returns to the closet, without the item. Saved outfits that used the item still show it.

  **Failure scenarios**
  - 4a. The user taps "Cancel".
    - 4a1. The item stays in the closet.
  - 5a. The item was already removed, for example on the user's other device.
    - 5a1. The app shows "Couldn't delete item" with the message "This item is no longer in your closet."

  - **Expected Behaviors:**

    | **Scenario Steps** | **Test Case Steps** |
    | ------------------ | ------------------- |
    | 1. The user opens an item in their closet. | Each test adds "E2E Remove Tee" (a top) and "E2E Remove Jeans" (a bottom) to the tester's closet, and saves an outfit "E2E Remove Outfit" of the two.<br>Open the app, wait for the card (tagged `closet_item`) named "E2E Remove Tee", and click it. |
    | 2. The user taps "Delete item". | Scroll to the button labelled "Delete item" and click it. |
    | 3. The app asks "Delete (item's name)?", explaining "It will be removed from your closet." | Check that "Delete E2E Remove Tee?" and "It will be removed from your closet." are displayed. |
    | 4. The user taps "Delete". | `deletingAnItem_removesItFromTheClosetButNotFromSavedOutfits`: click "Delete". |
    | 5. The app returns to the closet, without the item. Saved outfits that used the item still show it. | Wait for the details to close.<br>Check that the button labelled "Add clothing" is displayed and that no card is "E2E Remove Tee".<br>Wait for the back-end's closet to no longer have the item.<br>Click "Outfits" in the bottom navigation bar, wait for the outfit card (tagged `outfit_card`) "E2E Remove Outfit", and click it.<br>Check that "Edit outfit" is displayed, and that "E2E Remove Tee" (tagged `outfit_item_choice`) is listed and selected.<br>Check that the back-end's outfit still has the item. |
    | 4a. The user taps "Cancel". | `cancelling_keepsTheItem`: click "Cancel". |
    | 4a1. The item stays in the closet. | Wait for the dialog to close, and check that the item's details ("E2E Remove Tee") are still displayed.<br>Check that the back-end's closet still has the item.<br>Click "Back", and check that the card "E2E Remove Tee" is displayed. |
    | 5a. The item was already removed, for example on the user's other device. | `itemAlreadyRemovedOnAnotherDevice_showsWhyItCantBeDeleted`: after step 3, remove the item through the back-end, as the tester's other device would.<br>Click "Delete". |
    | 5a1. The app shows "Couldn't delete item" with the message "This item is no longer in your closet." | Wait up to 10 seconds for the text "Couldn't delete item", and check that "This item is no longer in your closet." is displayed.<br>Click "OK", and check that the back-end's closet doesn't have the item. |

  - **Test Logs:** see the [Manage Closet test logs](#manage-closet-test-logs) after Remove Items from Wash Bin.

- **Use Case: Add Items in Wash Bin**

  **Main success scenario**
  1. The user opens the Closet tab.
  2. The user opens a clean item, or taps "Select" and selects several items.
  3. The user taps "Move to wash bin".
  4. The app moves the items to the wash bin, which leaves them out of generated outfits. An item's details show "In the wash bin" and "Left out of generated outfits until it's clean."
  5. In the closet, the cards of those items show the wash bin badge, and the "Wash bin" filter shows how many items are in the wash bin.

  **Failure scenarios**
  - 3a. The items can't be updated (no network, or the server is unavailable).
    - 3a1. The app shows "Couldn't move (number) item(s) to the wash bin" with the reason, for example "Couldn't reach the server. Check your connection and try again.", and the items stay clean.

  - **Expected Behaviors:**

    | **Scenario Steps** | **Test Case Steps** |
    | ------------------ | ------------------- |
    | 1. The user opens the Closet tab. | Each test adds "E2E Wash Tee" (a top) and "E2E Wash Jeans" (a bottom) to the tester's closet. Both are clean.<br>Open the app and wait for the card (tagged `closet_item`) named "E2E Wash Jeans". |
    | 2. The user opens a clean item, or taps "Select" and selects several items. | `movingAnItemToTheWashBin_marksItAndLeavesItOutOfOutfits`: click the card "E2E Wash Tee", and check that "Clean" is displayed.<br><br>`movingSelectedItemsToTheWashBin_marksThemAll`: click "Select", and check that "Tap items to select" is displayed. Click the cards "E2E Wash Tee" and "E2E Wash Jeans", and check that "2 selected" is displayed. |
    | 3. The user taps "Move to wash bin". | Click "Move to wash bin" (scrolling to it on the item's details). |
    | 4. The app moves the items to the wash bin, which leaves them out of generated outfits. An item's details show "In the wash bin" and "Left out of generated outfits until it's clean." | `movingAnItemToTheWashBin_marksItAndLeavesItOutOfOutfits`: wait for the button labelled "Mark clean", and check that "In the wash bin" and "Left out of generated outfits until it's clean." are displayed.<br>Check that the back-end has the item as not clean.<br><br>`movingSelectedItemsToTheWashBin_marksThemAll`: wait for the selection to end ("Select" is displayed again), and check that the back-end has both items as not clean. |
    | 5. In the closet, the cards of those items show the wash bin badge, and the "Wash bin" filter shows how many items are in the wash bin. | Click "Back" (single item only).<br>Wait for the card of each moved item to show the badge tagged `wash_bin_badge`; in the single-item test, check that "E2E Wash Jeans" has no badge.<br>Check that the filter shows "Wash bin (n)", where n is the number of items the back-end has as not clean. |
    | 3a. The items can't be updated (no network, or the server is unavailable). | `noConnection_leavesTheItemClean`: do step 1, click the card "E2E Wash Tee", then turn off the emulator's Wi-Fi and mobile data and wait until the back-end can't be reached.<br>Scroll to "Move to wash bin" and click it. |
    | 3a1. The app shows "Couldn't move (number) item(s) to the wash bin" with the reason, for example "Couldn't reach the server. Check your connection and try again.", and the items stay clean. | Wait up to 10 seconds for the text "Couldn't move 1 item to the wash bin", and check that "Couldn't reach the server. Check your connection and try again." is displayed.<br>Click "OK", and check that "Clean" and "Move to wash bin" are still displayed.<br>Turn the Wi-Fi and mobile data back on, and check that the back-end still has the item as clean. |

  - **Test Logs:** see the [Manage Closet test logs](#manage-closet-test-logs) after Remove Items from Wash Bin.

- **Use Case: Remove Items from Wash Bin**

  **Main success scenario**
  1. The user opens the Closet tab and taps the "Wash bin" filter.
  2. The app shows only the items in the wash bin, each with the wash bin badge.
  3. The user opens an item, or taps "Select" and selects several items.
  4. The user taps "Mark clean".
  5. The items are clean again and leave the wash bin. An item's details show "Clean".

  **Failure scenarios**
  - 2a. The wash bin has no items, or none of the selected category.
    - 2a1. The app shows "Your wash bin is empty" (or "No (category) in the wash bin") with "Clothes in the wash bin are left out of generated outfits."
  - 4a. The items can't be updated (no network, or the server is unavailable).
    - 4a1. The app shows "Couldn't mark (number) item(s) clean" with the reason, for example "Couldn't reach the server. Check your connection and try again.", and the items stay in the wash bin.

  - **Expected Behaviors:**

    | **Scenario Steps** | **Test Case Steps** |
    | ------------------ | ------------------- |
    | 1. The user opens the Closet tab and taps the "Wash bin" filter. | Each test adds "E2E Wash Bin Tee" (a top) and "E2E Wash Bin Jeans" (a bottom) to the tester's closet, and moves both to the wash bin through the back-end.<br>Open the app, wait for the card (tagged `closet_item`) named "E2E Wash Bin Jeans", and click the filter labelled "Wash bin (n)". |
    | 2. The app shows only the items in the wash bin, each with the wash bin badge. | Wait for the card "E2E Wash Bin Tee", and check that every card shown has the badge tagged `wash_bin_badge`. |
    | 3. The user opens an item, or taps "Select" and selects several items. | `markingAnItemClean_takesItOutOfTheWashBin`: click the card "E2E Wash Bin Tee", and check that "In the wash bin" is displayed.<br><br>`markingSelectedItemsClean_takesThemAllOutOfTheWashBin`: click "Select", click the cards "E2E Wash Bin Tee" and "E2E Wash Bin Jeans", and check that "2 selected" is displayed. |
    | 4. The user taps "Mark clean". | Click "Mark clean" (scrolling to it on the item's details). |
    | 5. The items are clean again and leave the wash bin. An item's details show "Clean". | `markingAnItemClean_takesItOutOfTheWashBin`: wait for the button labelled "Move to wash bin", and check that "Clean" is displayed and that the back-end has the item as clean.<br>Click "Back", wait for the card "E2E Wash Bin Tee" to leave the wash bin, and check that the card "E2E Wash Bin Jeans" is still displayed.<br><br>`markingSelectedItemsClean_takesThemAllOutOfTheWashBin`: wait for both cards to leave the wash bin, and check that the back-end has both items as clean. |
    | 2a. The wash bin has no items, or none of the selected category. | `noItemsOfACategoryInTheWashBin_saysSo`: find a category with nothing in the tester's wash bin (the test is skipped if there is none; the test's own items are a top and a bottom, so there almost always is one).<br>Do steps 1 and 2, then scroll the filter to that category and click it. |
    | 2a1. The app shows "Your wash bin is empty" (or "No (category) in the wash bin") with "Clothes in the wash bin are left out of generated outfits." | Check that "No (category) in the wash bin" (for example "No outerwear in the wash bin") and "Clothes in the wash bin are left out of generated outfits." are displayed, and that there are no cards. |
    | 4a. The items can't be updated (no network, or the server is unavailable). | `noConnection_leavesTheItemInTheWashBin`: do steps 1 and 2, click the card "E2E Wash Bin Tee", then turn off the emulator's Wi-Fi and mobile data and wait until the back-end can't be reached.<br>Scroll to "Mark clean" and click it. |
    | 4a1. The app shows "Couldn't mark (number) item(s) clean" with the reason, for example "Couldn't reach the server. Check your connection and try again.", and the items stay in the wash bin. | Wait up to 10 seconds for the text "Couldn't mark 1 item clean", and check that "Couldn't reach the server. Check your connection and try again." is displayed.<br>Click "OK", and check that "In the wash bin" is still displayed.<br>Turn the Wi-Fi and mobile data back on, and check that the back-end still has the item as not clean. |

  - <a id="manage-closet-test-logs"></a>**Test Logs** (Browse Items, Edit Items, Remove Items, Add Items in Wash Bin and Remove Items from Wash Bin):
    ```
    > Task :app:connectedDebugAndroidTest
    Starting 17 tests on Pixel_9(AVD) - 16
    com.example.cpen321application.e2e.BrowseClosetTest > categoryWithNoItems_saysSoAndSuggestsAnother[Pixel_9(AVD) - 16] SKIPPED
    Pixel_9(AVD) - 16 Tests 3/17 completed. (1 skipped) (0 failed)
    ...
    Pixel_9(AVD) - 16 Tests 17/17 completed. (1 skipped) (0 failed)
    BUILD SUCCESSFUL in 3m 43s

    Pixel 9 emulator, API 36, deployed back-end:
    com.example.cpen321application.e2e.BrowseClosetTest
      closet_showsNewestItemsFirstAndFiltersThemByCategory              PASSED (13.98 s)
      closetThatCantLoad_canBeLoadedAgainOnceOnline                     PASSED (15.49 s)
      categoryWithNoItems_saysSoAndSuggestsAnother                      SKIPPED (3.59 s)
    com.example.cpen321application.e2e.EditItemTest
      savingNewDetails_showsThemOnTheItemAndInTheCloset                 PASSED (12.39 s)
      emptyField_cantBeSaved                                            PASSED (29.56 s)
      cancelling_leavesTheItemUnchanged                                 PASSED (9.09 s)
      itemRemovedOnAnotherDevice_cantBeSaved                            PASSED (8.20 s)
    com.example.cpen321application.e2e.RemoveItemTest
      deletingAnItem_removesItFromTheClosetButNotFromSavedOutfits       PASSED (11.71 s)
      cancelling_keepsTheItem                                           PASSED (8.24 s)
      itemAlreadyRemovedOnAnotherDevice_showsWhyItCantBeDeleted         PASSED (9.78 s)
    com.example.cpen321application.e2e.AddToWashBinTest
      movingAnItemToTheWashBin_marksItAndLeavesItOutOfOutfits           PASSED (8.78 s)
      movingSelectedItemsToTheWashBin_marksThemAll                      PASSED (9.75 s)
      noConnection_leavesTheItemClean                                   PASSED (16.64 s)
    com.example.cpen321application.e2e.RemoveFromWashBinTest
      markingAnItemClean_takesItOutOfTheWashBin                         PASSED (8.91 s)
      markingSelectedItemsClean_takesThemAllOutOfTheWashBin             PASSED (8.68 s)
      noItemsOfACategoryInTheWashBin_saysSo                             PASSED (7.65 s)
      noConnection_leavesTheItemInTheWashBin                            PASSED (14.25 s)
    ```
    `categoryWithNoItems_saysSoAndSuggestsAnother` was skipped because the account we ran it with has items in every category; on a new account it runs.

- **Use Case: Generate Daily Outfit**

  **Main success scenario**
  1. The user taps "Generate outfit" on the Outfits screen.
  2. The app shows a list of occasions (casual, work, formal and workout).
  3. The user selects an occasion.
  4. The app shows a loading indicator while the outfit is generated from the user's clean clothes, the occasion and the current weather.
  5. The app displays the generated outfit's items, with the weather it was based on (for example "Based on the weather: 12°C, light rain").
  6. The user saves the outfit, or taps "Regenerate" to get a different one.

  **Failure scenarios**
  - 1a. The user's clean clothes do not include at least one top and one bottom.
    - 1a1. The app shows "Couldn't generate an outfit" with a message naming what is missing, for example "Your clean clothes don't include a bottom. Add one to your closet or empty your wash bin."
  - 4a. The outfit generation service is unavailable or does not respond in time.
    - 4a1. The app shows "Couldn't generate an outfit" with the message "Outfits aren't available right now. Try again later." and a "Try again" button.
  - 4b. The current weather cannot be retrieved.
    - 4b1. The app generates the outfit without the weather and shows "The weather wasn't considered for this outfit."
  - 4c. The user doesn't allow the app to use their location.
    - 4c1. The app shows "Couldn't generate an outfit" with the message "Fabricate needs your approximate location to dress you for the weather. Allow location access and try again, or turn it on in your device's settings." and a "Try again" button.

  - **Expected Behaviors:**

    | **Scenario Steps** | **Test Case Steps** |
    | ------------------ | ------------------- |
    | 1. The user taps "Generate outfit" on the Outfits screen. | Add the test top and bottom to the tester's closet.<br>Click "Outfits" in the bottom navigation bar.<br>Check that the text "My Outfits" is present on screen.<br>Click the button tagged `generate_outfit_button`. |
    | 2. The app shows a list of occasions (casual, work, formal and workout). | Check that the text "What's the occasion?" and the options tagged `occasion_casual`, `occasion_work`, `occasion_formal` and `occasion_workout` are displayed. |
    | 3. The user selects an occasion. | Click the option tagged `occasion_casual` (`occasion_work` in `regenerating_showsAnotherOutfitWithoutSavingTheFirst`). |
    | 4. The app shows a loading indicator while the outfit is generated from the user's clean clothes, the occasion and the current weather. | Wait up to 10 seconds for the loading indicator (tagged `generating_outfit`), and check that it is displayed.<br>Wait up to 120 seconds for the generated outfit's name (tagged `generated_outfit_name`). |
    | 5. The app displays the generated outfit's items, with the weather it was based on (for example "Based on the weather: 12°C, light rain"). | Check that the heading "Casual outfit" (or "Work outfit") is present.<br>Check that the weather text (tagged `generated_outfit_weather`) contains "Based on the weather:".<br>Check that there is at least one item (tagged `generated_outfit_item`), and that each one shows the name of one of the tester's clean clothes, read from the back-end (`GET /clothing`). |
    | 6. The user saves the outfit, or taps "Regenerate" to get a different one. | `generatingAnOutfit_showsItWithTheWeatherAndSavesIt`: scroll to the button tagged `save_generated_outfit` and click it.<br>Wait for the generated outfit to close, then check that the text "My Outfits" is present and that the first outfit card (tagged `outfit_card`) shows the outfit's name.<br>Check that the back-end has exactly one new outfit, with that name and the occasion "casual".<br><br>`regenerating_showsAnotherOutfitWithoutSavingTheFirst`: after steps 1-5 for a Work outfit, scroll to the button tagged `regenerate_outfit` and click it.<br>Repeat the checks of steps 4 and 5.<br>Check that the back-end has no new outfit. |
    | 1a. The user's clean clothes do not include at least one top and one bottom. | `noCleanBottom_showsWhatIsMissing`: add only the test top to the tester's closet, and mark every clean bottom in it as dirty.<br>Do steps 1-3 with the Casual occasion. |
    | 1a1. The app shows "Couldn't generate an outfit" with a message naming what is missing, for example "Your clean clothes don't include a bottom. Add one to your closet or empty your wash bin." | Wait up to 120 seconds for the error (tagged `generated_outfit_error`).<br>Check that the texts "Couldn't generate an outfit" and "Your clean clothes don't include a bottom. Add one to your closet or empty your wash bin." are present.<br>Check that there is no "Try again" button.<br>Check that the back-end has no new outfit. |
    | 4a. The outfit generation service is unavailable or does not respond in time. | Not automated: it needs the generator to fail on purpose, and the front-end end-to-end tests use the real back-end with no mocking. The back-end side is covered by the mocked `POST /outfits/generate` test "Generator unavailable", and the app's error message and "Try again" button by `OutfitsScreenTest.kt` (`unavailableServiceCanBeRetried`), which runs the Outfits screen with a fake back-end. |
    | 4b. The current weather cannot be retrieved. | Not automated, for the same reason. The back-end side is covered by the mocked `POST /outfits/generate` test "Weather unavailable", and the app's message by `OutfitsScreenTest.kt` (`missingWeatherIsCalledOut`). |
    | 4c. The user doesn't allow the app to use their location. | Not automated end to end: the test grants location access, and taking it away mid-test would affect the other end-to-end tests. The error "Couldn't generate an outfit", its "Try again" button and that no request is sent to the back-end are covered by `OutfitsScreenTest.kt` (`unavailableLocationExplainsWhyItsNeededWithoutCallingTheBackEnd`). |

  - **Test Logs:** see the [Create Outfit test logs](#create-outfit-test-logs) after Browse Past Outfits.

- **Use Case: Save Outfits**

  **Main success scenario**
  1. The user taps "Create outfit" on the Outfits screen, or generates an outfit (Generate Daily Outfit, steps 1-5).
  2. For a new outfit, the app shows a name field and the user's clothes by category, and "Save outfit" is disabled with "Give the outfit a name and pick at least one item."
  3. The user names the outfit and picks its items.
  4. The user taps "Save outfit", or "Save" on the generated outfit.
  5. The app shows the outfit list, with the new outfit first.

  **Failure scenarios**
  - 3a. The outfit has no name or no items.
    - 3a1. "Save outfit" stays disabled, with "Give the outfit a name and pick at least one item."
  - 3b. The user has picked as many items of a category as an outfit can have (2 tops, 1 bottom, 1 outerwear piece, 1 dress, 1 pair of shoes or 3 accessories).
    - 3b1. The app shows the count, for example "1 of 1", and "An outfit can have at most 1 bottom. Deselect one to pick another.", and the category's other items can't be picked until one is deselected.
  - 3c. Another of the user's outfits has exactly the same items.
    - 3c1. "Save outfit" stays disabled, with "You already have an outfit with these items: “(outfit's name)”."
  - 4a. The outfit can't be saved (no network, or the server is unavailable).
    - 4a1. The app shows the reason under the outfit's items, for example "Couldn't reach the server. Check your connection and try again.", and keeps the outfit open, so the user can tap "Save outfit" again.

  - **Expected Behaviors:**

    | **Scenario Steps** | **Test Case Steps** |
    | ------------------ | ------------------- |
    | 1. The user taps "Create outfit" on the Outfits screen, or generates an outfit (Generate Daily Outfit, steps 1-5). | Each test adds "E2E Save Tee" (a top) and "E2E Save Jeans" (a bottom) to the tester's closet, then opens the app, clicks "Outfits" in the bottom navigation bar and checks that "My Outfits" is displayed.<br><br>`buildingAnOutfit_savesItFirstInTheList`: click the button tagged `create_outfit_button`.<br><br>`savingAGeneratedOutfit_savesItFirstInTheList`: give the emulator the fixed location, click the button tagged `generate_outfit_button`, then the option tagged `occasion_casual`. Wait up to 120 seconds for the generated outfit's name (tagged `generated_outfit_name`), and read the names of its items (tagged `generated_outfit_item`). |
    | 2. For a new outfit, the app shows a name field and the user's clothes by category, and "Save outfit" is disabled with "Give the outfit a name and pick at least one item." | Check that "New outfit", the field tagged `outfit_name` and the category "Tops" are displayed.<br>Check that the button tagged `save_outfit_button` is disabled, and that "Give the outfit a name and pick at least one item." is displayed. |
    | 3. The user names the outfit and picks its items. | Type "E2E Saved Outfit" in the name field.<br>Click the items (tagged `outfit_item_choice`) "E2E Save Tee" and "E2E Save Jeans", and check that each is selected. |
    | 4. The user taps "Save outfit", or "Save" on the generated outfit. | `buildingAnOutfit_savesItFirstInTheList`: check that the button tagged `save_outfit_button` is enabled, and click it.<br><br>`savingAGeneratedOutfit_savesItFirstInTheList`: scroll to the button tagged `save_generated_outfit` and click it. |
    | 5. The app shows the outfit list, with the new outfit first. | `buildingAnOutfit_savesItFirstInTheList`: wait for "New outfit" to close, and check that the first outfit card (tagged `outfit_card`) shows "E2E Saved Outfit".<br>Check that the back-end has exactly one new outfit, named "E2E Saved Outfit", with the two items.<br><br>`savingAGeneratedOutfit_savesItFirstInTheList`: wait for the generated outfit to close, and check that the first outfit card shows its name.<br>Check that the back-end has exactly one new outfit, with that name and the items the generated outfit showed. |
    | 3a. The outfit has no name or no items. | `outfitWithoutANameOrItems_cantBeSaved`: do steps 1 and 2, type "E2E Saved Outfit" in the name field and check that the save button is still disabled.<br>Click "E2E Save Tee" and check that the button is enabled, then clear the name field. |
    | 3a1. "Save outfit" stays disabled, with "Give the outfit a name and pick at least one item." | Check that the save button is disabled and that "Give the outfit a name and pick at least one item." is displayed.<br>Click "Back", check that "My Outfits" is displayed, and that the back-end has no new outfit. |
    | 3b. The user has picked as many items of a category as an outfit can have (2 tops, 1 bottom, 1 outerwear piece, 1 dress, 1 pair of shoes or 3 accessories). | `fullCategory_cantTakeAnotherItem`: also add "E2E Save Shorts" (a bottom) to the tester's closet, then do steps 1 and 2.<br>Click "E2E Save Jeans" and check that it is selected. |
    | 3b1. The app shows the count, for example "1 of 1", and "An outfit can have at most 1 bottom. Deselect one to pick another.", and the category's other items can't be picked until one is deselected. | Check that the message tagged `outfit_limit_bottom` shows "An outfit can have at most 1 bottom. Deselect one to pick another.", and that "E2E Save Shorts" is disabled.<br>Click "E2E Save Jeans" again to deselect it, and check that "E2E Save Shorts" is enabled. |
    | 3c. Another of the user's outfits has exactly the same items. | `sameItemsAsAnotherOutfit_cantBeSavedAgain`: also save an outfit "E2E Existing Outfit" of "E2E Save Tee" and "E2E Save Jeans" through the back-end, then do steps 1-3. |
    | 3c1. "Save outfit" stays disabled, with "You already have an outfit with these items: “(outfit's name)”." | Check that the save button is disabled and that "You already have an outfit with these items: “E2E Existing Outfit”." is displayed.<br>Check that the back-end has no outfit other than "E2E Existing Outfit". |
    | 4a. The outfit can't be saved (no network, or the server is unavailable). | `noConnection_keepsTheOutfitToSaveAgain`: do steps 1-3, then turn off the emulator's Wi-Fi and mobile data and wait until the back-end can't be reached.<br>Click the save button. |
    | 4a1. The app shows the reason under the outfit's items, for example "Couldn't reach the server. Check your connection and try again.", and keeps the outfit open, so the user can tap "Save outfit" again. | Wait up to 10 seconds for "Couldn't reach the server. Check your connection and try again.", and check that "New outfit" and the name "E2E Saved Outfit" are still displayed.<br>Turn the Wi-Fi and mobile data back on, and click the save button again.<br>Check step 5 as in `buildingAnOutfit_savesItFirstInTheList`. |

  - **Test Logs:** see the [Create Outfit test logs](#create-outfit-test-logs) after Browse Past Outfits.

- **Use Case: Browse Past Outfits**

  **Main success scenario**
  1. The user opens the Outfits tab.
  2. The app shows the user's saved outfits, newest first, each with its name and the photos of its items.
  3. The user taps an outfit.
  4. The app opens it, with its name and its items picked among the user's clothes.
  5. The user changes its name or items and taps "Save changes", or taps "Delete outfit" and confirms with "Delete" ("Delete this outfit?", "Its clothes stay in your closet.").
  6. The app shows the outfit list with the changed outfit, or without the deleted one. A deleted outfit's clothes stay in the closet.

  **Failure scenarios**
  - 2a. The outfits can't be loaded (no network, or the server is unavailable).
    - 2a1. The app shows "Couldn't load your outfits" with the reason, for example "Couldn't reach the server. Check your connection and try again.", and a "Try again" button.
    - 2a2. The user taps "Try again" and the app repeats step 2.
  - 5a. The user clears the name or unpicks every item.
    - 5a1. "Save changes" is disabled, with "Give the outfit a name and pick at least one item."
  - 5b. The outfit was deleted in the meantime, for example on the user's other device.
    - 5b1. The app shows "This outfit no longer exists." and the outfit stays open.
  - 5c. The user taps "Cancel" instead of "Delete".
    - 5c1. The outfit stays open, and stays in the list.

  Changes to an outfit's items follow the same category limits and duplicate check as a new outfit, in the same editor; those failures are tested under Save Outfits (3b and 3c).

  - **Expected Behaviors:**

    | **Scenario Steps** | **Test Case Steps** |
    | ------------------ | ------------------- |
    | 1. The user opens the Outfits tab. | Each test adds "E2E Outfit Tee" (a top), "E2E Outfit Jeans" and "E2E Outfit Shorts" (bottoms) to the tester's closet, and saves an outfit "E2E Past Outfit" of the tee and the jeans.<br>Open the app, click "Outfits" in the bottom navigation bar, and check that "My Outfits" is displayed. |
    | 2. The app shows the user's saved outfits, newest first, each with its name and the photos of its items. | Wait up to 10 seconds for an outfit card (tagged `outfit_card`) named "E2E Past Outfit", and check that it is the first card. |
    | 3. The user taps an outfit. | Click the card "E2E Past Outfit". |
    | 4. The app opens it, with its name and its items picked among the user's clothes. | Check that "Edit outfit" is displayed and that the field tagged `outfit_name` shows "E2E Past Outfit".<br>Check that the items (tagged `outfit_item_choice`) "E2E Outfit Tee" and "E2E Outfit Jeans" are selected, and "E2E Outfit Shorts" is not. |
    | 5. The user changes its name or items and taps "Save changes", or taps "Delete outfit" and confirms with "Delete" ("Delete this outfit?", "Its clothes stay in your closet."). | `editingAnOutfit_savesItsNewNameAndItems`: replace the name with "E2E Renamed Outfit", click "E2E Outfit Jeans" and "E2E Outfit Shorts", and click "Save changes".<br><br>`deletingAnOutfit_keepsItsClothesInTheCloset`: scroll to "Delete outfit" and click it, check that "Delete this outfit?" and "Its clothes stay in your closet." are displayed, and click "Delete". |
    | 6. The app shows the outfit list with the changed outfit, or without the deleted one. A deleted outfit's clothes stay in the closet. | `editingAnOutfit_savesItsNewNameAndItems`: wait for "Edit outfit" to close, check that the card "E2E Renamed Outfit" is displayed and that no card is "E2E Past Outfit".<br>Check that the back-end's outfit has the new name and the tee and the shorts.<br><br>`deletingAnOutfit_keepsItsClothesInTheCloset`: wait for "Edit outfit" to close, and check that no card is "E2E Past Outfit" and that the back-end no longer has the outfit.<br>Check that the back-end's closet still has the tee and the jeans, click "Closet", and check that their cards (tagged `closet_item`) are displayed. |
    | 2a. The outfits can't be loaded (no network, or the server is unavailable). | **Ignored (`@Ignore`) since Dec 2, 2026:** it depends on the emulator's Wi-Fi reconnecting in time, which made it flaky. The same error and "Try again" are covered by `BrowseClosetTest` (failure 2a of Browse Items) and `OutfitsScreenTest`.<br>`outfitsThatCantLoad_canBeLoadedAgainOnceOnline`: turn off the emulator's Wi-Fi and mobile data and wait until the back-end can't be reached.<br>Open the app and click "Outfits". |
    | 2a1. The app shows "Couldn't load your outfits" with the reason, for example "Couldn't reach the server. Check your connection and try again.", and a "Try again" button. | Wait up to 10 seconds for "Couldn't load your outfits", and check that "Couldn't reach the server. Check your connection and try again." is displayed. |
    | 2a2. The user taps "Try again" and the app repeats step 2. | Turn the Wi-Fi and mobile data back on, and click "Try again".<br>Wait up to 10 seconds for the card "E2E Past Outfit", and check that it is the first card. |
    | 5a. The user clears the name or unpicks every item. | `outfitWithoutANameOrItems_cantBeSaved`: do steps 1-4, clear the name field, and check that the button tagged `save_outfit_button` is disabled.<br>Type "E2E Past Outfit" again, then click "E2E Outfit Tee" and "E2E Outfit Jeans" to unpick them. |
    | 5a1. "Save changes" is disabled, with "Give the outfit a name and pick at least one item." | Check that the save button is disabled and that "Give the outfit a name and pick at least one item." is displayed.<br>Click "Back", and check that the back-end's outfit still has the tee and the jeans. |
    | 5b. The outfit was deleted in the meantime, for example on the user's other device. | `outfitDeletedOnAnotherDevice_cantBeSaved`: do steps 1-4, then delete the outfit through the back-end, as the tester's other device would.<br>Add " 2" to the name and click "Save changes". |
    | 5b1. The app shows "This outfit no longer exists." and the outfit stays open. | Wait up to 10 seconds for "This outfit no longer exists.", and check that "Edit outfit" is still displayed. |
    | 5c. The user taps "Cancel" instead of "Delete". | `cancellingTheDelete_keepsTheOutfit`: do steps 1-4, click "Delete outfit", then "Cancel". |
    | 5c1. The outfit stays open, and stays in the list. | Wait for "Delete this outfit?" to close, and check that "Edit outfit" is still displayed.<br>Click "Back", check that the card "E2E Past Outfit" is displayed, and that the back-end still has the outfit. |

  - <a id="create-outfit-test-logs"></a>**Test Logs** (Generate Daily Outfit, Save Outfits and Browse Past Outfits):
    ```
    > Task :app:connectedDebugAndroidTest
    Starting 15 tests on Pixel_9(AVD) - 16
    Pixel_9(AVD) - 16 Tests 1/15 completed. (0 skipped) (0 failed)
    ...
    Pixel_9(AVD) - 16 Tests 14/15 completed. (0 skipped) (0 failed)
    Finished 15 tests on Pixel_9(AVD) - 16
    BUILD SUCCESSFUL in 4m

    Pixel 9 emulator, API 36, deployed back-end:
    com.example.cpen321application.e2e.GenerateOutfitTest
      generatingAnOutfit_showsItWithTheWeatherAndSavesIt              PASSED (11.19 s)
      regenerating_showsAnotherOutfitWithoutSavingTheFirst            PASSED (13.89 s)
      noCleanBottom_showsWhatIsMissing                                PASSED (10.32 s)
    com.example.cpen321application.e2e.SaveOutfitTest
      buildingAnOutfit_savesItFirstInTheList                          PASSED (10.80 s)
      savingAGeneratedOutfit_savesItFirstInTheList                    PASSED (16.95 s)
      outfitWithoutANameOrItems_cantBeSaved                           PASSED (13.21 s)
      fullCategory_cantTakeAnotherItem                                PASSED (17.70 s)
      sameItemsAsAnotherOutfit_cantBeSavedAgain                       PASSED (13.17 s)
      noConnection_keepsTheOutfitToSaveAgain                          PASSED (21.05 s)
    com.example.cpen321application.e2e.BrowseOutfitsTest
      editingAnOutfit_savesItsNewNameAndItems                         PASSED (10.76 s)
      deletingAnOutfit_keepsItsClothesInTheCloset                     PASSED (13.90 s)
      outfitsThatCantLoad_canBeLoadedAgainOnceOnline                  PASSED (17.63 s)
      outfitWithoutANameOrItems_cantBeSaved                           PASSED (12.17 s)
      outfitDeletedOnAnotherDevice_cantBeSaved                        PASSED (10.58 s)
      cancellingTheDelete_keepsTheOutfit                              PASSED (10.77 s)
    ```

    This run is from before `outfitsThatCantLoad_canBeLoadedAgainOnceOnline` was ignored; it is now reported as skipped.

- **Use Case: Create Outfits in a Room**

  **Main success scenario**
  1. The user opens the Rooms screen, which shows when each room expires, and selects a room, or creates one, invites friends from their friend list, and chooses to share their whole closet or only the items they pick. Creating a room makes the user its host.
  2. The app shows the room's chat and the shared outfit board.
  3. The user sends a chat message, or adds an item the host shared to the shared outfit board or removes an item from it.
  4. The message or outfit change appears on every room member's screen.
  5. If the user is the host, they tap "Save outfit" to save the shared outfit to their outfits. Other members don't see the button.

  **Failure scenarios**
  - 1a. The user has no friends in their friend list to invite.
    - 1a1. The app explains that rooms are for friends, who are added by sending them a friend request from the Profile screen.
  - 3a. The connection to the server is lost.
    - 3a1. The app shows a "Reconnecting…" banner and disables sending until the connection is restored.
  - 4a. Another member leaves the room.
    - 4a1. The app shows the notice "(member's name) left the room." in the chat, and the room continues for the remaining members.
  - 4b. The user missed a live update, for example while their connection was down.
    - 4b1. The user pulls down on the room to reload its outfit, closet and chat and reconnect.

  - **Expected Behaviors:**

    | **Scenario Steps** | **Test Case Steps** |
    | ------------------ | ------------------- |
    | 1. The user opens the Rooms screen, which shows when each room expires, and selects a room, or creates one, invites friends from their friend list, and chooses to share their whole closet or only the items they pick. Creating a room makes the user its host. | `roomWithAFriend_sharesMessagesAndOutfitChangesLive`: make User A and User B friends, and add "E2E Room Tee" and "E2E Room Jeans" to User A's closet.<br>Click "Rooms" in the bottom navigation bar, then the button tagged `create_room`.<br>Type "E2E Test Room" in the field tagged `room_name_field`, check the box (tagged `friend_checkbox`) next to User B's name, and click "Create".<br>At the end of the test, click "Back" and check that a room card (tagged `room_item`) shows "E2E Test Room" and "Expires in 1 day". |
    | 2. The app shows the room's chat and the shared outfit board. | Wait up to 10 seconds for the room to connect: the chat input (tagged `chat_input`) is present and the banner tagged `reconnecting_banner` is not.<br>Check that the texts "E2E Test Room" and "Shared outfit", the button tagged `add_board_item` and, since User A is the host, the button tagged `save_room_outfit` are displayed. |
    | 3. The user sends a chat message, or adds an item the host shared to the shared outfit board or removes an item from it. | User B sends "Hi from User B" (User B step 1).<br>Type "Hi from User A" in the chat input and click the button tagged `send_message`.<br>Click the button tagged `add_board_item`, then the item tagged `closet_picker_item` named "E2E Room Tee".<br>User B adds "E2E Room Jeans" from User A's closet (User B step 3).<br>After step 5, click "Remove E2E Room Tee" on the board. |
    | 4. The message or outfit change appears on every room member's screen. | Wait up to 3 minutes for a chat message (tagged `chat_message`) showing User B's name and "Hi from User B".<br>Wait up to 10 seconds for "Hi from User A" to be present; User B checks it appears (User B step 2).<br>Wait up to 10 seconds for one item (tagged `board_item`) on the board; User B checks it appears (User B step 3).<br>Wait up to 3 minutes for two items on the board, and check that "Remove E2E Room Jeans" is present.<br>After removing "E2E Room Tee", wait up to 10 seconds for one item on the board; User B checks it's gone (User B step 4). |
    | 5. If the user is the host, they tap "Save outfit" to save the shared outfit to their outfits. Other members don't see the button. | Click the button tagged `save_room_outfit`.<br>Wait up to 10 seconds for the notice "Outfit saved to your outfits."<br>Check that the back-end has exactly one new outfit for User A, holding "E2E Room Tee" and "E2E Room Jeans".<br>User B checks they have no "Save outfit" button (User B step 3). |
    | 1a. The user has no friends in their friend list to invite. | `noFriends_explainsHowToAddOne`: skip unless User B is User A's only friend, then remove User B as a friend.<br>Click "Rooms" in the bottom navigation bar, then the button tagged `create_room`. |
    | 1a1. The app explains that rooms are for friends, who are added by sending them a friend request from the Profile screen. | Check that text containing "Rooms are for styling with friends." is displayed, that there is no room name field (tagged `room_name_field`), and that "Create" is disabled, then click "Cancel".<br>Send User B a friend request, and wait up to 3 minutes for User B to accept it. |
    | 3a. The connection to the server is lost. | In `roomWithAFriend_sharesMessagesAndOutfitChangesLive`, after step 4: turn off the emulator's Wi-Fi and mobile data. |
    | 3a1. The app shows a "Reconnecting…" banner and disables sending until the connection is restored. | Wait up to 30 seconds for the banner tagged `reconnecting_banner`, and check that it shows "Reconnecting…".<br>Type "Back online" in the chat input, and check that the send button and the button tagged `add_board_item` are disabled.<br>After one minute, turn the Wi-Fi and mobile data back on, and wait up to 30 seconds for the banner to disappear.<br>Check that the send button is enabled, click it, and wait for "Back online" to be present; User B checks it appears (User B step 6). |
    | 4b. The user missed a live update, for example while their connection was down. | While User A is offline, User B sends "Sent while you were away" (User B step 5). |
    | 4b1. The user pulls down on the room to reload its outfit, closet and chat and reconnect. | Once the banner is gone, swipe down on the chat.<br>Wait up to 10 seconds for "Sent while you were away" to be present. |
    | 4a. Another member leaves the room. | User B leaves the room (User B step 6). |
    | 4a1. The app shows the notice "(member's name) left the room." in the chat, and the room continues for the remaining members. | Wait up to 3 minutes for the notice "(User B's name) left the room."<br>Send "Still here" and wait for it to be present in the chat. |

  - **Test Logs:** To be added after the next two-tester run. The test compiles against the current app, but it hasn't been run since rooms changed to use the host's closet, because it needs a second team member acting as User B.

- **Use Case: Add People in Friendlist**

  **Main success scenario**
  1. The user opens Profile and taps their friends.
  2. The app shows the Friends screen: a field to add a friend by email, and the tabs Friends, Requests and Sent.
  3. The user types another user's email and taps "Send".
  4. The app shows "Friend request sent to (name)." and lists the request under Sent until it's answered.
  5. A request another user sent the user is listed under Requests, and the user taps "Accept".
  6. The app shows "You and (name) are now friends." and lists them under Friends.

  **Failure scenarios**
  - 3a. No user has that email, it's the user's own email, or they are already friends.
    - 3a1. The app shows "No user has that email", "You can't send yourself a friend request" or "You are already friends", and no request is sent.
  - 4a. The user taps "Cancel" on a request under Sent.
    - 4a1. The request is removed.
  - 5a. The user taps "Decline" on a request under Requests.
    - 5a1. The request is removed, and they don't become friends.

  - **Expected Behaviors:**

    | **Scenario Steps** | **Test Case Steps** |
    | ------------------ | ------------------- |
    | 1. The user opens Profile and taps their friends. | Open the app, click "Profile" in the top bar and then in its menu, and click the card tagged `friends_card`. |
    | 2. The app shows the Friends screen: a field to add a friend by email, and the tabs Friends, Requests and Sent. | Check that "Friends" and the field tagged `add_friend_email` are displayed. |
    | 3. The user types another user's email and taps "Send". | `requestsCanBeSentCancelledDeclinedAndAccepted` (with User B): first remove User B as a friend and any request between them through the back-end.<br>Type User B's email and click "Send". |
    | 4. The app shows "Friend request sent to (name)." and lists the request under Sent until it's answered. | Wait for "Friend request sent to (User B's name).", click the "Sent" tab, and check that a row tagged `outgoing_request` shows User B's email.<br>Check that the back-end has one request between them. |
    | 4a. The user taps "Cancel" on a request under Sent. | Click "Cancel" in User B's row. |
    | 4a1. The request is removed. | Wait for the row to disappear, and check that the back-end has no request between them. |
    | 5a. The user taps "Decline" on a request under Requests. | User B sends User A a friend request; wait up to 3 minutes for it.<br>Reopen the app and the Friends screen, check that a row tagged `incoming_request` shows User B's email, and click "Decline" in it. |
    | 5a1. The request is removed, and they don't become friends. | Wait for the row to disappear, and check that the back-end has no request between them and that User B isn't a friend. |
    | 5. A request another user sent the user is listed under Requests, and the user taps "Accept". | User B sends User A a request again; wait for it.<br>Reopen the app and the Friends screen, and click "Accept" in User B's row. |
    | 6. The app shows "You and (name) are now friends." and lists them under Friends. | Wait for "You and (User B's name) are now friends.", click the "Friends" tab, and check that a row tagged `friend_row` shows User B's email.<br>Check that the back-end has User B as a friend. |
    | 3a. No user has that email, it's the user's own email, or they are already friends. | `unknownEmail_saysNoOneHasIt`: type an email nobody has (`nobody.e2e.<time>@example.com`) and click "Send".<br>`ownEmail_cantBeAdded`: type the tester's own email and click "Send".<br>`existingFriend_cantBeAddedAgain`: type a friend's email and click "Send". |
    | 3a1. The app shows "No user has that email", "You can't send yourself a friend request" or "You are already friends", and no request is sent. | Wait for the matching message.<br>For the friend: check that there is no row under Sent for them, and that they are still listed under Friends. |

  - **Test Logs:** see the [Friends and Social test logs](#friends-and-social-test-logs) after Browse Room Owner's Outfit.

- **Use Case: Remove People from Friendlist**

  **Main success scenario**
  1. The user opens their friends (Profile > Friends).
  2. The user taps the menu next to a friend, then "Remove friend".
  3. The app asks "Remove (name)?", explaining that they'll stop seeing each other's posts and can't invite each other to rooms.
  4. The user taps "Remove".
  5. The app shows "Removed (name) from your friends." and they are no longer listed.

  **Failure scenarios**
  - 4a. The user taps "Keep".
    - 4a1. The friend stays in the list.

  - **Expected Behaviors:**

    | **Scenario Steps** | **Test Case Steps** |
    | ------------------ | ------------------- |
    | 1. The user opens their friends (Profile > Friends). | Open the app and the Friends screen, click the "Friends" tab, and wait for the friend's row (tagged `friend_row`). |
    | 2. The user taps the menu next to a friend, then "Remove friend". | Click "More options for (name)", then "Remove friend". |
    | 3. The app asks "Remove (name)?", explaining that they'll stop seeing each other's posts and can't invite each other to rooms. | Check that "Remove (name)?" and the explanation are displayed. |
    | 4. The user taps "Remove". | `removingAFriend_takesThemOffTheList` (with User B as the friend): click the button tagged `confirm_remove_friend`. |
    | 5. The app shows "Removed (name) from your friends." and they are no longer listed. | Wait for "Removed (User B's name) from your friends." and for their row to disappear, and check that the back-end no longer has them as a friend.<br>Afterwards, send User B a new request, which User B accepts. |
    | 4a. The user taps "Keep". | `keepingAFriend_leavesThemOnTheList` (with the tester's first friend): click "Keep". |
    | 4a1. The friend stays in the list. | Wait for the dialog to close, check that the friend's row is still displayed, that "Removed (name) from your friends." isn't, and that the back-end still has them as a friend. |

  - **Test Logs:** see the [Friends and Social test logs](#friends-and-social-test-logs) after Browse Room Owner's Outfit.

- **Use Case: Post Daily Outfits**

  **Main success scenario**
  1. The user opens the Social tab and taps "Post Outfit".
  2. The app asks whether to take a photo or choose one from the gallery.
  3. The user chooses a photo.
  4. The app shows the photo with an optional caption field.
  5. The user writes a caption.
  6. The user taps "Share".
  7. The post appears first in the feed, marked as the user's, with no likes yet.

  **Failure scenarios**
  - 3a. The user closes the gallery without choosing a photo.
    - 3a1. Nothing is posted.
  - 6a. The user taps "Cancel" instead.
    - 6a1. Nothing is posted.
  - 6b. The post can't be shared (no network, or the server is unavailable).
    - 6b1. The app shows the reason in the post dialog and keeps it open, so the user can tap "Share" again.

  - **Expected Behaviors:**

    | **Scenario Steps** | **Test Case Steps** |
    | ------------------ | ------------------- |
    | 1. The user opens the Social tab and taps "Post Outfit". | Add `shirt.jpg` to the photo library. Open the app, click "Social", then the button tagged `create_post_button`. |
    | 2. The app asks whether to take a photo or choose one from the gallery. | Check that "Share today's outfit" and "Take photo" are displayed, and click "Choose from gallery". |
    | 3. The user chooses a photo. | With UI Automator, select the newest photo in the photo picker. |
    | 4. The app shows the photo with an optional caption field. | Wait for the post dialog's Share button (tagged `submit_post_button`), and check that "Selected outfit preview" is displayed. |
    | 5. The user writes a caption. | Type "E2E outfit of the day" in the field tagged `post_caption_input`. |
    | 6. The user taps "Share". | `sharingAPhoto_showsItFirstInTheFeed`: click the Share button. |
    | 7. The post appears first in the feed, marked as the user's, with no likes yet. | Wait for the dialog to close. Check that the first post (tagged `social_post_card`) shows the caption, "(You)" and "Be the first to like", and that the back-end has exactly one new post by the tester, with that caption. |
    | 3a. The user closes the gallery without choosing a photo. | `closingThePhotoPicker_sharesNothing`: do steps 1-2, then press Back in the photo picker. |
    | 3a1. Nothing is posted. | Check that the "Post Outfit" button is displayed, that there is no post dialog, and that the back-end has no new post. |
    | 6a. The user taps "Cancel" instead. | `cancellingThePost_sharesNothing`: do steps 1-5, then click "Cancel". |
    | 6a1. Nothing is posted. | Wait for the dialog to close, and check that the back-end has no new post. |
    | 6b. The post can't be shared (no network, or the server is unavailable). | `noConnection_keepsThePostToShareAgain`: do steps 1-5, turn off the emulator's Wi-Fi and mobile data, and click Share. |
    | 6b1. The app shows the reason in the post dialog and keeps it open, so the user can tap "Share" again. | Wait for "Couldn't reach the server. Check your connection and try again." and check that the dialog is still open.<br>Turn the network back on, click Share again, wait for the dialog to close, and check that the back-end has the post. |

  - **Test Logs:** see the [Friends and Social test logs](#friends-and-social-test-logs) after Browse Room Owner's Outfit.

- **Use Case: Like Your Friend's Outfits**

  **Main success scenario**
  1. The user opens the Social tab.
  2. The app shows today's posts from the user and their friends, each with its number of likes.
  3. The user taps the like button on a friend's post.
  4. The post shows the like ("1 like"), and the button becomes "Unlike".
  5. The user taps "Unlike".
  6. The post goes back to "Be the first to like".

  **Failure scenarios**
  - 3a. The like can't be saved (no network).
    - 3a1. The app shows "Couldn't reach the server. Check your connection and try again." and the post is unchanged.
  - 3b. The post was deleted or has expired.
    - 3b1. The app shows "This post is no longer available or has expired."

  - **Expected Behaviors:**

    | **Scenario Steps** | **Test Case Steps** |
    | ------------------ | ------------------- |
    | 1. The user opens the Social tab. | If User B has no post with the caption "E2E post from User B" today, User B shares one; wait up to 3 minutes for it.<br>Open the app and click "Social". |
    | 2. The app shows today's posts from the user and their friends, each with its number of likes. | Wait for the post (tagged `social_post_card`) with User B's caption, and check that it shows "Be the first to like". |
    | 3. The user taps the like button on a friend's post. | `likingAFriendsPost_countsTheLikeUntilItsTakenBack`: click the button tagged `like_post_button` labelled "Like" on User B's post. |
    | 4. The post shows the like ("1 like"), and the button becomes "Unlike". | Wait for the button to be labelled "Unlike", check that the post shows "1 like", and that the back-end has the post as liked by the tester. |
    | 5. The user taps "Unlike". | Click "Unlike". |
    | 6. The post goes back to "Be the first to like". | Wait for the button to be labelled "Like", check that the post shows "Be the first to like", and that the back-end has no likes on it. |
    | 3a. The like can't be saved (no network). | `noConnection_leavesTheLikeUnchanged`: do steps 1-2, turn off the emulator's Wi-Fi and mobile data, and click "Like". |
    | 3a1. The app shows "Couldn't reach the server. Check your connection and try again." and the post is unchanged. | Wait for the message, click "OK", and check that the post still shows "Be the first to like". Turn the network back on, and check that the back-end has the post as not liked. |
    | 3b. The post was deleted or has expired. | `postRemovedByItsAuthor_cantBeLiked`: do steps 1-2, then User B deletes the post; wait for it. Click "Like". |
    | 3b1. The app shows "This post is no longer available or has expired." | Wait for the message and click "OK". |

  - **Test Logs:** see the [Friends and Social test logs](#friends-and-social-test-logs) after Browse Room Owner's Outfit.

- **Use Case: Create a Room**

  **Main success scenario**
  1. The user opens Rooms and taps "Create room".
  2. The app asks for the room's name and which friends to invite.
  3. The user types a name and picks at least one friend.
  4. The user taps "Create".
  5. The new room opens, with its chat and shared outfit, and the user as its host.
  6. Back on the Rooms screen, the room is listed first, with its members and when it expires.

  **Failure scenarios**
  - 1a. The user has no friends to invite: see Create Outfits in a Room, failure 1a (`JoinRoomTest.noFriends_explainsHowToAddOne`).
  - 3a. The name is empty or no friend is picked.
    - 3a1. "Create" stays disabled.

  - **Expected Behaviors:**

    | **Scenario Steps** | **Test Case Steps** |
    | ------------------ | ------------------- |
    | 1. The user opens Rooms and taps "Create room". | Open the app, click "Rooms" in the top bar, and click the button tagged `create_room`. |
    | 2. The app asks for the room's name and which friends to invite. | Check that the field tagged `room_name_field`, "Invite friends" and the checkbox (tagged `friend_checkbox`) next to the tester's first friend are displayed, and that "Create" is disabled. |
    | 3. The user types a name and picks at least one friend. | `creatingARoom_opensItAndListsItFirst`: type "E2E Created Room" and check the friend's box. |
    | 4. The user taps "Create". | Click "Create". |
    | 5. The new room opens, with its chat and shared outfit, and the user as its host. | Wait for the room to connect (the field tagged `chat_input` is shown and the banner tagged `reconnecting_banner` isn't). Check that "E2E Created Room", "Shared outfit", the button tagged `add_board_item` and, for the host, the one tagged `save_room_outfit` are displayed.<br>Check that the back-end has one more room with that name, hosted by the tester, with the friend as a member. |
    | 6. Back on the Rooms screen, the room is listed first, with its members and when it expires. | Click "Back", and check that the first room card (tagged `room_item`) shows "E2E Created Room", the friend's name and "Expires in 1 day". |
    | 3a. The name is empty or no friend is picked. | `roomWithoutANameOrFriend_cantBeCreated`: type the name and check that "Create" is disabled; check the friend's box and check that it is enabled; clear the name. |
    | 3a1. "Create" stays disabled. | Check that "Create" is disabled, click "Cancel", and check that the back-end has no new room. |

  - **Test Logs:** see the [Friends and Social test logs](#friends-and-social-test-logs) after Browse Room Owner's Outfit.

- **Use Case: Join a Room**

  **Main success scenario**
  1. The user opens Rooms.
  2. The app lists the rooms they belong to, with when each expires.
  3. The user taps a room.
  4. The app shows the room's chat and shared outfit board, connected live.

  **Failure scenarios**
  - 2a. The rooms can't be loaded (no network).
    - 2a1. The app shows "Couldn't reach the server. Check your connection and try again." with "Try again".
    - 2a2. The user taps "Try again" and the app repeats step 2.
  - 4a. The connection to the room is lost.
    - 4a1. The app shows "Reconnecting…" and disables sending and adding items until the connection is back.

  - **Expected Behaviors:**

    | **Scenario Steps** | **Test Case Steps** |
    | ------------------ | ------------------- |
    | 1. The user opens Rooms. | Each test creates a room "E2E Joined Room" with the tester's first friend through the back-end. Open the app and click "Rooms" in the top bar. |
    | 2. The app lists the rooms they belong to, with when each expires. | Wait for a room card (tagged `room_item`) named "E2E Joined Room", and check that it shows "Expires in 1 day". |
    | 3. The user taps a room. | `openingARoom_showsItsBoardAndChat`: click the room card. |
    | 4. The app shows the room's chat and shared outfit board, connected live. | Wait for the room to connect, and check that "E2E Joined Room", "Shared outfit" and the buttons tagged `add_board_item` and `save_room_outfit` are displayed. |
    | 2a. The rooms can't be loaded (no network). | `roomsThatCantLoad_canBeLoadedAgainOnceOnline`: turn off the emulator's Wi-Fi and mobile data, open the app and click "Rooms". |
    | 2a1. The app shows "Couldn't reach the server. Check your connection and try again." with "Try again". | Wait for the message. |
    | 2a2. The user taps "Try again" and the app repeats step 2. | Turn the network back on, click "Try again", and do the checks of step 2. |
    | 4a. The connection to the room is lost. | `lostConnection_disablesTheRoomUntilItsBack`: do steps 1-4, then turn off the emulator's Wi-Fi and mobile data. |
    | 4a1. The app shows "Reconnecting…" and disables sending and adding items until the connection is back. | Wait up to 30 seconds for the banner tagged `reconnecting_banner` showing "Reconnecting…", type a message, and check that the send button and the add button are disabled.<br>Turn the network back on, wait up to 30 seconds for the banner to disappear, and check that both buttons are enabled. |

  - **Test Logs:** see the [Friends and Social test logs](#friends-and-social-test-logs) after Browse Room Owner's Outfit.

- **Use Case: Leave a Room**

  **Main success scenario**
  1. The user is in a room.
  2. The user taps "Back".
  3. The app returns to the Rooms screen, where the room stays listed until it expires. The other members see "(name) left the room." (tested by `JoinRoomTest`, Create Outfits in a Room failure 4a).

  - **Expected Behaviors:**

    | **Scenario Steps** | **Test Case Steps** |
    | ------------------ | ------------------- |
    | 1. The user is in a room. | `leavingARoom_keepsItInTheListUntilItExpires`: create a room "E2E Left Room" with the tester's first friend through the back-end. Open the app, click "Rooms", click the first room card (named "E2E Left Room"), and wait for the room to connect. |
    | 2. The user taps "Back". | Click "Back". |
    | 3. The app returns to the Rooms screen, where the room stays listed until it expires. | Check that the button tagged `create_room` is displayed and that the first room card shows "E2E Left Room" and "Expires in 1 day". Check that the back-end still lists the room for the tester, with the same expiry. |

  - **Test Logs:** see the [Friends and Social test logs](#friends-and-social-test-logs) after Browse Room Owner's Outfit.

- **Use Case: Browse Room Owner's Outfit**

  **Main success scenario**
  1. The user opens a room a friend hosts.
  2. The app shows the room with the shared outfit made from the host's clothes.
  3. The user sees the items on the shared outfit; only the host can save it.
  4. The user taps the add button.
  5. The app lists the rest of the host's closet ("Add from (host)'s closet").

  - **Expected Behaviors:**

    | **Scenario Steps** | **Test Case Steps** |
    | ------------------ | ------------------- |
    | 1. The user opens a room a friend hosts. | `roomFromAFriendsCloset_showsTheirOutfitAndCloset` (with User B): User B creates a room "E2E Room by User B" with User A and adds clothes to its shared outfit; wait up to 3 minutes for it.<br>Open the app, click "Rooms", and click the newest card named "E2E Room by User B". |
    | 2. The app shows the room with the shared outfit made from the host's clothes. | Wait for the room to connect. |
    | 3. The user sees the items on the shared outfit; only the host can save it. | Check that there are as many items (tagged `board_item`) as the back-end's room has, each showing its name, and that there is no button tagged `save_room_outfit`. |
    | 4. The user taps the add button. | Click the button tagged `add_board_item`. |
    | 5. The app lists the rest of the host's closet ("Add from (host)'s closet"). | Check that "Add from (User B's name)'s closet" is displayed with at least one item (tagged `closet_picker_item`), then click "Close". |

  - <a id="friends-and-social-test-logs"></a>**Test Logs** (Add People in Friendlist, Remove People from Friendlist, Post Daily Outfits, Like Your Friend's Outfits, Create a Room, Join a Room, Leave a Room and Browse Room Owner's Outfit), run with the tester alone, so the tests that need User B were skipped:
    ```
    > Task :app:connectedDebugAndroidTest
    Pixel 9 emulator, API 36, deployed back-end:
    com.example.cpen321application.e2e.AddFriendTest
      unknownEmail_saysNoOneHasIt                                       PASSED (17.84 s)
      ownEmail_cantBeAdded                                              PASSED (17.58 s)
      existingFriend_cantBeAddedAgain                                   PASSED (29.78 s)
      requestsCanBeSentCancelledDeclinedAndAccepted                     SKIPPED (needs User B)
    com.example.cpen321application.e2e.RemoveFriendTest
      keepingAFriend_leavesThemOnTheList                                PASSED (22.36 s)
      removingAFriend_takesThemOffTheList                               SKIPPED (needs User B)
    com.example.cpen321application.e2e.PostOutfitTest
      sharingAPhoto_showsItFirstInTheFeed                               PASSED (28.05 s)
      closingThePhotoPicker_sharesNothing                               PASSED (19.17 s)
      cancellingThePost_sharesNothing                                   PASSED (26.88 s)
      noConnection_keepsThePostToShareAgain                             PASSED (40.49 s)
    com.example.cpen321application.e2e.LikePostTest
      likingAFriendsPost_countsTheLikeUntilItsTakenBack                 SKIPPED (needs User B)
      noConnection_leavesTheLikeUnchanged                               SKIPPED (needs User B)
      postRemovedByItsAuthor_cantBeLiked                                SKIPPED (needs User B)
    com.example.cpen321application.e2e.CreateRoomTest
      creatingARoom_opensItAndListsItFirst                              PASSED (18.93 s)
      roomWithoutANameOrFriend_cantBeCreated                            PASSED (19.30 s)
    com.example.cpen321application.e2e.OpenRoomTest
      openingARoom_showsItsBoardAndChat                                 PASSED (13.19 s)
      roomsThatCantLoad_canBeLoadedAgainOnceOnline                      PASSED (19.78 s)
      lostConnection_disablesTheRoomUntilItsBack                        PASSED (41.99 s)
    com.example.cpen321application.e2e.LeaveRoomTest
      leavingARoom_keepsItInTheListUntilItExpires                       PASSED (12.75 s)
    com.example.cpen321application.e2e.BrowseRoomOutfitTest
      roomFromAFriendsCloset_showsTheirOutfitAndCloset                  SKIPPED (needs User B)
    ```
    The tests marked "needs User B" still need a run with a second tester, like `JoinRoomTest`.
