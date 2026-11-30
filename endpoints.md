# osu! API v2 — Daftar Endpoint

## beatmaps
- [ ] `DELETE /api/v2/beatmaps/:beatmap/tags/:tag` — DELETE api/v2/beatmaps/{beatmap}/tags/{tag}
- [ ] `GET /api/v2/beatmaps` — Get Beatmaps
- [x] `GET /api/v2/beatmaps/:beatmap` — Get Beatmap
- [x] `GET /api/v2/beatmaps/:beatmap/scores` — Get Beatmap scores
- [x] `GET /api/v2/beatmaps/:beatmap/scores/users/:user` — Get a User Beatmap score
- [ ] `GET /api/v2/beatmaps/:beatmap/scores/users/:user/all` — Get a User Beatmap scores
- [ ] `GET /api/v2/beatmaps/:beatmap/solo-scores` — Get Beatmap scores (non-legacy)
- [ ] `GET /api/v2/beatmaps/lookup` — Lookup Beatmap
- [ ] `GET /api/v2/beatmaps/packs` — Get Beatmap Packs
- [ ] `GET /api/v2/beatmaps/packs/:pack` — Get Beatmap Pack
- [ ] `POST /api/v2/beatmaps/:beatmap/attributes` — Get Beatmap Attributes
- [ ] `POST /api/v2/beatmaps/:beatmap/solo/scores` — POST api/v2/beatmaps/{beatmap}/solo/scores
- [ ] `PUT /api/v2/beatmaps/:beatmap/solo/scores/:token` — PUT api/v2/beatmaps/{beatmap}/solo/scores/{token}
- [ ] `PUT /api/v2/beatmaps/:beatmap/tags/:tag` — PUT api/v2/beatmaps/{beatmap}/tags/{tag}

## beatmapsets
- [x] `GET /api/v2/beatmapsets/:beatmapset` — GET api/v2/beatmapsets/{beatmapset}
- [ ] `GET /api/v2/beatmapsets/:beatmapset/download` — GET api/v2/beatmapsets/{beatmapset}/download
- [ ] `GET /api/v2/beatmapsets/:beatmapset/ratings` — GET api/v2/beatmapsets/{beatmapset}/ratings
- [ ] `GET /api/v2/beatmapsets/discussions` — Get Beatmapset Discussions
- [ ] `GET /api/v2/beatmapsets/discussions/posts` — Get Beatmapset Discussion Posts
- [ ] `GET /api/v2/beatmapsets/discussions/votes` — Get Beatmapset Discussion Votes
- [ ] `GET /api/v2/beatmapsets/events` — GET api/v2/beatmapsets/events
- [ ] `GET /api/v2/beatmapsets/lookup` — GET api/v2/beatmapsets/lookup
- [x] `GET /api/v2/beatmapsets/search` — Search Beatmapset
- [x] `POST /api/v2/beatmapsets/:beatmapset/favourites` — POST api/v2/beatmapsets/{beatmapset}/favourites
- [ ] `POST /api/v2/beatmapsets/:beatmapset/ratings` — POST api/v2/beatmapsets/{beatmapset}/ratings

## blocks
- [ ] `DELETE /api/v2/blocks/:block` — DELETE api/v2/blocks/{block}
- [ ] `GET /api/v2/blocks` — GET api/v2/blocks
- [ ] `POST /api/v2/blocks` — POST api/v2/blocks

## changelog
- [ ] `GET /api/v2/changelog` — Get Changelog Listing
- [ ] `GET /api/v2/changelog/:changelog` — Lookup Changelog Build
- [ ] `GET /api/v2/changelog/:stream/:build` — Get Changelog Build

## chat
- [ ] `DELETE /api/v2/chat/channels/:channel/users/:user` — Leave Channel
- [ ] `GET /api/v2/chat/channels` — Get Channel List
- [ ] `GET /api/v2/chat/channels/:channel` — Get Channel
- [ ] `GET /api/v2/chat/channels/:channel/messages` — Get Channel Messages
- [ ] `GET /api/v2/chat/presence` — GET api/v2/chat/presence [DEPRECATED]
- [ ] `GET /api/v2/chat/updates` — Get Updates
- [ ] `POST /api/v2/chat/ack` — Chat Keepalive
- [ ] `POST /api/v2/chat/channels` — Create Channel
- [ ] `POST /api/v2/chat/channels/:channel/messages` — Send Message to Channel
- [ ] `POST /api/v2/chat/new` — Create New PM
- [ ] `PUT /api/v2/chat/channels/:channel/mark-as-read/:message` — Mark Channel as Read
- [ ] `PUT /api/v2/chat/channels/:channel/users/:user` — Join Channel

## comments
- [ ] `DELETE /api/v2/comments/:comment` — Delete Comment
- [ ] `DELETE /api/v2/comments/:comment/vote` — Remove Comment vote
- [ ] `GET /api/v2/comments` — Get Comments
- [ ] `GET /api/v2/comments/:comment` — Get a Comment
- [ ] `POST /api/v2/comments` — Post a new comment
- [ ] `POST /api/v2/comments/:comment/vote` — Add Comment vote
- [ ] `PUT /api/v2/comments/:comment` — Edit Comment

## events
- [ ] `GET /api/v2/events` — Get Events

## forums
- [ ] `GET /api/v2/forums` — Get Forum Listing
- [ ] `GET /api/v2/forums/:forum` — Get Forum and Topics
- [ ] `GET /api/v2/forums/topics` — Get Topic Listing
- [ ] `GET /api/v2/forums/topics/:topic` — Get Topic and Posts
- [ ] `POST /api/v2/forums/topics` — Create Topic
- [ ] `POST /api/v2/forums/topics/:topic/lock` — Lock Topic
- [ ] `POST /api/v2/forums/topics/:topic/move` — POST api/v2/forums/topics/{topic}/move
- [ ] `POST /api/v2/forums/topics/:topic/pin` — Pin Topic
- [ ] `POST /api/v2/forums/topics/:topic/reply` — Reply Topic
- [ ] `PUT /api/v2/forums/posts/:post` — Edit Post
- [ ] `PUT /api/v2/forums/topics/:topic` — Edit Topic

## friends
- [ ] `DELETE /api/v2/friends/:friend` — DELETE api/v2/friends/{friend}
- [x] `GET /api/v2/friends` — GET api/v2/friends
- [ ] `POST /api/v2/friends` — POST api/v2/friends

## matches
- [ ] `GET /api/v2/matches` — Get Matches Listing
- [ ] `GET /api/v2/matches/:match` — Get Match

## me
- [ ] `GET /api/v2/me/:mode` — Get Own Data
- [x] `GET /api/v2/me/beatmapset-favourites` — GET api/v2/me/beatmapset-favourites
- [ ] `GET /api/v2/me/download-quota-check` — GET api/v2/me/download-quota-check
- [ ] `PUT /api/v2/me/achievements/:achievementId` — PUT api/v2/me/achievements/{achievementId}
- [ ] `PUT /api/v2/me/options` — PUT api/v2/me/options

## news
- [ ] `GET /api/v2/news` — Get News Listing
- [ ] `GET /api/v2/news/:news` — Get News Post

## notifications
- [ ] `GET /api/v2/notifications` — Get Notifications
- [ ] `POST /api/v2/notifications/mark-read` — Mark Notifications as Read

## oauth
- [ ] `DELETE /api/v2/oauth/tokens/current` — Revoke current token

## rankings
- [x] `GET /api/v2/rankings/:mode/:type` — Get Ranking
- [ ] `GET /api/v2/rankings/kudosu` — Get Kudosu Ranking

## reports
- [ ] `POST /api/v2/reports` — POST api/v2/reports

## rooms
- [ ] `DELETE /api/v2/rooms/:room` — DELETE api/v2/rooms/{room}
- [ ] `DELETE /api/v2/rooms/:room/users/:user` — DELETE api/v2/rooms/{room}/users/{user}
- [ ] `GET /api/v2/rooms` — Get Multiplayer Rooms
- [ ] `GET /api/v2/rooms/:room` — GET api/v2/rooms/{room}
- [ ] `GET /api/v2/rooms/:room/events` — GET api/v2/rooms/{room}/events
- [ ] `GET /api/v2/rooms/:room/leaderboard` — GET api/v2/rooms/{room}/leaderboard
- [ ] `GET /api/v2/rooms/:room/playlist/:playlist/scores` — Get Scores
- [ ] `GET /api/v2/rooms/:room/playlist/:playlist/scores/:score` — Get a Score
- [ ] `GET /api/v2/rooms/:room/playlist/:playlist/scores/users/:user` — Get User High Score
- [ ] `POST /api/v2/rooms` — POST api/v2/rooms
- [ ] `POST /api/v2/rooms/:room/playlist/:playlist/scores` — POST api/v2/rooms/{room}/playlist/{playlist}/scores
- [ ] `PUT /api/v2/rooms/:room/playlist/:playlist/scores/:score` — PUT api/v2/rooms/{room}/playlist/{playlist}/scores/{score}
- [ ] `PUT /api/v2/rooms/:room/users/:user` — PUT api/v2/rooms/{room}/users/{user}

## score-pins
- [ ] `DELETE /api/v2/score-pins/:score` — Unpin Score
- [ ] `POST /api/v2/score-pins/:score/reorder` — Reorder Pinned Score
- [ ] `PUT /api/v2/score-pins/:score` — Pin Score

## scores
- [ ] `GET /api/v2/scores` — Get Scores
- [ ] `GET /api/v2/scores/:ruleset/:score` — GET api/v2/scores/{ruleset}/{score}
- [ ] `GET /api/v2/scores/:ruleset/:score/download` — GET api/v2/scores/{ruleset}/{score}/download
- [ ] `GET /api/v2/scores/:score` — GET api/v2/scores/{score}
- [ ] `GET /api/v2/scores/:score/download` — GET api/v2/scores/{score}/download

## screenshots
- [ ] `POST /api/v2/screenshots` — POST api/v2/screenshots

## search
- [x] `GET /api/v2/search` — Search

## seasonal-backgrounds
- [ ] `GET /api/v2/seasonal-backgrounds` — GET api/v2/seasonal-backgrounds

## session
- [ ] `POST /api/v2/session/verify` — POST api/v2/session/verify
- [ ] `POST /api/v2/session/verify/mail-fallback` — POST api/v2/session/verify/mail-fallback
- [ ] `POST /api/v2/session/verify/reissue` — POST api/v2/session/verify/reissue

## spotlights
- [ ] `GET /api/v2/spotlights` — Get Spotlights

## suggestions
- [ ] `GET /api/v2/suggestions/wiki` — GET api/v2/suggestions/wiki

## tags
- [ ] `GET /api/v2/tags` — GET api/v2/tags

## teams
- [ ] `GET /api/v2/teams/:team/:ruleset` — Get Team

## users
- [ ] `GET /api/v2/users` — Get Users
- [x] `GET /api/v2/users/:user/:mode` — Get User
- [ ] `GET /api/v2/users/:user/beatmaps-passed` — Search Beatmaps Passed
- [x] `GET /api/v2/users/:user/beatmapsets/:type` — Get User Beatmaps
- [ ] `GET /api/v2/users/:user/kudosu` — Get User Kudosu
- [ ] `GET /api/v2/users/:user/recent_activity` — Get User Recent Activity
- [x] `GET /api/v2/users/:user/scores/:type` — Get User Scores
- [ ] `GET /api/v2/users/lookup` — GET api/v2/users/lookup

## wiki
- [ ] `GET /api/v2/wiki/:locale/:path` — Get Wiki Page

## tambahan (varian yang dipakai app)
- [x] `GET /api/v2/me` — Get current user (me)
- [x] `GET /api/v2/users/@{username}` — Get user by username (varian `GET /users/:user`)
- [x] `GET /api/v2/users/:user` — Get user (varian, mode opsional)

total 123