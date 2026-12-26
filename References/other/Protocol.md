# Game protocol

Revision 578. Generated from `ClientProt.java`, `ServerProt.java` and `ZoneProt.java`.

## Upstream

| Opcode | Name                        | Jagex name                    | Description                          |
|-------:|-----------------------------|-------------------------------|--------------------------------------|
|      0 | `OPOBJ_EXAMINE`             | Unknown                       | Obj examine                          |
|      1 | `MESSAGE_PRIVATE`           | `MESSAGE_PRIVATE`             | Send private message                 |
|      2 | `IF_BUTTON3`                | `IF_BUTTON3`                  | Component operation 3                |
|      3 | `OPLOC2`                    | `OPLOC2`                      | Loc operation 2                      |
|      4 | `IF_BUTTON2`                | `IF_BUTTON2`                  | Component operation 2                |
|      5 | `OPOBJ2`                    | `OPOBJ2`                      | ObjStack operation 2                 |
|      6 | `IF_ON_GROUNDITEM`          | `OPOBJT`                      | Use component on ObjStack            |
|      7 | `EVENT_CAMERA_POSITION`     | `EVENT_CAMERA_POSITION`       | Camera rotation                      |
|      8 | `WINDOW_STATUS`             | `WINDOW_STATUS`               | Display mode and window size         |
|      9 | `IF_ON_LOC`                 | `OPLOCT`                      | Use component on loc                 |
|     10 | `IF_BUTTON7`                | `IF_BUTTON7`                  | Component operation 7                |
|     11 | `IF_ON_IF`                  | `IF_BUTTONT`                  | Use component on component           |
|     12 | `IF_BUTTON1`                | `IF_BUTTON1`                  | Component operation 1                |
|     13 | `IF_DRAG`                   | `IF_BUTTOND`                  | Drag component                       |
|     14 | `IF_BUTTON10`               | `IF_BUTTON10`                 | Component operation 10               |
|     15 | `CLAN_KICK`                 | `CLAN_KICKUSER`               | Kick user from clan chat             |
|     16 | `IGNORE_ADD`                | `IGNORELIST_ADD`              | Add ignore                           |
|     17 | `IF_BUTTON8`                | `IF_BUTTON8`                  | Component operation 8                |
|     18 | `FRIEND_ADD`                | `FRIENDLIST_ADD`              | Add friend                           |
|     19 | `MESSAGE_QUICKCHAT_PUBLIC`  | `MESSAGE_QUICKCHAT_PUBLIC`    | Send public quickchat message        |
|     20 | `SOUND_SONGEND`             | `SOUND_SONGEND`               | Song ended                           |
|     21 | `IF_BUTTON_CONTINUE`        | `RESUME_PAUSEBUTTON`          | Continue past dialog box             |
|     22 | `OPOBJ1`                    | `OPOBJ1`                      | ObjStack operation 1                 |
|     23 | `EVENT_KEYBOARD`            | Unknown                       | Keyboard input                       |
|     24 | `IGNORE_REMOVE`             | `IGNORELIST_DEL`              | Delete ignore                        |
|     25 | `TRANSMITVAR_VERIFYID`      | `TRANSMITVAR_VERIFYID`        | Verify ID variable changed           |
|     26 | `OPOBJ5`                    | `OPOBJ5`                      | ObjStack operation 5                 |
|     27 | `OPPLAYER7`                 | `OPPLAYER7`                   | Player operation 7                   |
|     28 | `OPNPC1`                    | `OPNPC1`                      | NPC operation 1                      |
|     29 | `RESUME_P_NAMEDIALOG`       | `RESUME_P_NAMEDIALOG`         | Enter name in dialog box             |
|     30 | `MESSAGE_QUICKCHAT_PRIVATE` | `MESSAGE_QUICKCHAT_PRIVATE`   | Send private quickchat message       |
|     31 | `OPNPC4`                    | `OPNPC4`                      | NPC operation 4                      |
|     32 | `OPPLAYER2`                 | `OPPLAYER2`                   | Player operation 2                   |
|     33 | `EVENT_FRAME_MAP_LOADED`    | Unknown                       | Map loaded event                     |
|     34 | `REFLECTION_CHECK`          | `REFLECTION_CHECK_REPLY`      | Reflection check results             |
|     35 | `OPPLAYER8`                 | `OPPLAYER8`                   | Player operation 8                   |
|     36 | `OPPLAYER5`                 | `OPPLAYER5`                   | Player operation 5                   |
|     37 | `EVENT_MOUSE_CLICK`         | `EVENT_MOUSE_CLICK`           | Mouse click                          |
|     38 | `FACE_HERE`                 | `FACE_SQUARE`                 | Face tile                            |
|     39 | `OPPLAYER1`                 | `OPPLAYER1`                   | Player operation 1                   |
|     40 | `OPLOC3`                    | `OPLOC3`                      | Loc operation 3                      |
|     41 | `OPPLAYER3`                 | `OPPLAYER3`                   | Player operation 3                   |
|     42 | `CLIENT_PREFERENCES`        | `CLIENT_DETAILOPTIONS_STATUS` | Graphics and audio options           |
|     43 | `IF_BUTTON4`                | `IF_BUTTON4`                  | Component operation 4                |
|     44 | `EVENT_APPLET_FOCUS`        | `EVENT_APPLET_FOCUS`          | Window focus changed                 |
|     45 | `OPPLAYER6`                 | `OPPLAYER6`                   | Player operation 6                   |
|     46 | `OPNPC_EXAMINE`             | Unknown                       | NPC examine                          |
|     47 | `OPLOC5`                    | `OPLOC5`                      | Loc operation 5                      |
|     48 | `IF_ON_PLAYER`              | `OPPLAYERT`                   | Use component on player              |
|     49 | `FRIEND_SETRANK`            | `FRIEND_SETRANK`              | Set clan member rank                 |
|     50 | `OPNPC2`                    | `OPNPC2`                      | NPC operation 2                      |
|     51 | `CLOSE_MODAL`               | `CLOSE_MODAL`                 | Modal interface closed               |
|     52 | `IF_ON_TILE`                | `APCOORDT`                    | Use component on tile                |
|     53 | `FRIEND_REMOVE`             | `FRIENDLIST_DEL`              | Delete friend                        |
|     54 | `IF_BUTTON9`                | `IF_BUTTON9`                  | Component operation 9                |
|     55 | `MAP_BUILD_COMPLETE`        | `MAP_BUILD_COMPLETE`          | Map build complete                   |
|     56 | `URL_REQUEST`               | `URL_REQUEST`                 | Request URL from server              |
|     57 | `IF_BUTTON6`                | `IF_BUTTON6`                  | Component operation 6                |
|     58 | `RESUME_P_OBJDIALOG`        | `RESUME_P_OBJDIALOG`          | Enter obj in dialog box              |
|     59 | `MOVE_MINIMAPCLICK`         | `MOVE_MINIMAPCLICK`           | Walk/run via minimap                 |
|     60 | `MESSAGE_PUBLIC`            | `MESSAGE_PUBLIC`              | Send public message                  |
|     61 | `EVENT_MOUSE_MOVE`          | `EVENT_MOUSE_MOVE`            | Mouse movement                       |
|     62 | `SET_CHATFILTERSETTINGS`    | `SET_CHATFILTERSETTINGS`      | Set chat filters                     |
|     63 | `IF_BUTTON5`                | `IF_BUTTON5`                  | Component operation 5                |
|     64 | `CLAN_JOIN_LEAVE`           | `CLAN_JOINCHAT_LEAVECHAT`     | Join or leave clan chat              |
|     65 | `WORLD_MAP_CLICK`           | `CLICKWORLDMAP`               | Click on world map                   |
|     66 | `OPLOC_EXAMINE`             | Unknown                       | Loc examine                          |
|     67 | `RESUME_P_COUNTDIALOG`      | `RESUME_P_COUNTDIALOG`        | Enter number in dialog box           |
|     68 | `OPNPC5`                    | `OPNPC5`                      | NPC operation 5                      |
|     69 | `OPPLAYER4`                 | `OPPLAYER4`                   | Player operation 4                   |
|     70 | `OPNPC3`                    | `OPNPC3`                      | NPC operation 3                      |
|     71 | `NO_TIMEOUT`                | `NO_TIMEOUT`                  | Keep-alive                           |
|     72 | `OPLOC4`                    | `OPLOC4`                      | Loc operation 4                      |
|     73 | `OPLOC1`                    | `OPLOC1`                      | Loc operation 1                      |
|     74 | `RESUME_P_STRINGDIALOG`     | `RESUME_P_STRINGDIALOG`       | Enter string in dialog box           |
|     75 | `IF_ON_NPC`                 | `OPNPCT`                      | Use component on NPC                 |
|     76 | `CLIENT_CHEAT`              | `CLIENT_CHEAT`                | Run :: command                       |
|     77 | `REPORT_ABUSE`              | `SEND_SNAPSHOT`               | Send abuse report                    |
|     78 | `MOVE_GAMECLICK`            | `MOVE_GAMECLICK`              | Walk/run via 3D viewport             |
|     79 | `OPOBJ4`                    | `OPOBJ4`                      | ObjStack operation 4                 |
|     80 | `OPOBJ3`                    | `OPOBJ3`                      | ObjStack operation 3                 |
|     81 | `EVENT_HOST_PING`           | Unknown                       | Host ping (client label: IDLE_TIMER) |

## Downstream

Maximum payload size: 5000 bytes.

| Opcode |         Length | Name                             | Jagex name                             | Description                                                     |
|-------:|---------------:|----------------------------------|----------------------------------------|-----------------------------------------------------------------|
|      0 |             10 | `GLOBAL_SPOT_ANIMATION`          | `SPOTANIM_SPECIFIC`                    | Spot animation on entity or coordinate, for this player         |
|      1 |              6 | `SOUND_AREA`                     | `SOUND_AREA`                           | Play area sound                                                 |
|      2 |              2 | `CHAT_FILTER_SETTINGS`           | `CHAT_FILTER_SETTINGS`                 | Set chat filters                                                |
|      3 |              3 | `OBJ_DEL`                        | `OBJ_DEL`                              | Delete ObjStack                                                 |
|      4 |              1 | `UPDATE_RUNENERGY`               | `UPDATE_RUNENERGY`                     | Update run energy                                               |
|      5 |              8 | `CAM_LOOK_AT`                    | `CAM_LOOKAT`                           | Camera look at                                                  |
|      6 | Variable short | `UPDATE_IGNORELIST`              | `UPDATE_IGNORELIST`                    | Update ignore list                                              |
|      7 |              2 | `UPDATE_RUNWEIGHT`               | `UPDATE_RUNWEIGHT`                     | Update run weight                                               |
|      8 |              2 | `UPDATE_REBOOT_TIMER`            | `UPDATE_REBOOT_TIMER`                  | System update countdown                                         |
|      9 |              8 | `IF_SETANIM`                     | `IF_SETANIM`                           | Animate component model                                         |
|     10 |  Variable byte | `IF_COMPONENT_24BIT_VALUES`      | Unknown                                | Set a 24-bit value on a range of child components (read by CS2) |
|     11 |  Variable byte | `SET_WALK_OPTION`                | `SET_MOVEACTION`                       | Change 'Walk here' text                                         |
|     12 |              3 | `ENTITY_RENDER_PRIORITY`         | `SETDRAWORDER`                         | Player/NPC render priority                                      |
|     13 |              5 | `OBJ_ADD`                        | `OBJ_ADD`                              | Add ObjStack                                                    |
|     14 |              6 | `CAM_FORCE_ANGLE`                | `CAM_FORCEANGLE`                       | Force camera angle                                              |
|     15 |             10 | `IF_DELAYED_STATE_13`            | Unknown                                | Queues component state 13; no apply branch found in client      |
|     16 |              7 | `LOC_ANIM_ABSOLUTE`              | `LOC_ANIM_SPECIFIC`                    | Animate loc at absolute coordinate, for this player             |
|     17 |              2 | `MINIMAP_FLAG`                   | `SET_MAP_FLAG`                         | Set minimap flag                                                |
|     18 | Variable short | `REFLECTION_CHEAT_CHECK`         | `REFLECTION_CHECKER`                   | Perform reflection check                                        |
|     19 |              0 | `FRIENDLIST_LOADING`             | Unknown                                | Set friend list status to 1 (loading)                           |
|     20 |              6 | `UPDATE_STAT`                    | `UPDATE_STAT`                          | Update skill level and experience                               |
|     21 |              3 | `DELETE_CLIENT_CONTAINER`        | `UPDATE_INV_STOP_TRANSMIT`             | Delete client inventory copy                                    |
|     22 |              8 | `VARC_LARGE`                     | `CLIENT_SETVARC_LARGE`                 | Set client variable (large)                                     |
|     23 |              8 | `CAM_SHAKE`                      | `CAM_SHAKE`                            | Shake camera                                                    |
|     24 |             12 | `IF_SET_PLAYER_BODY_MODEL`       | Unknown                                | Set component model type 5 (given player)                       |
|     25 |              8 | `CAM_MOVE_TO`                    | `CAM_MOVETO`                           | Move camera                                                     |
|     26 |             28 | `CLIENT_RANDOM_DATA`             | `UPDATE_UID192`                        | Update client unique ID                                         |
|     27 |              8 | `IF_SET_FONT`                    | Unknown                                | Set component font                                              |
|     28 |              6 | `IF_CLOSESUB`                    | `IF_CLOSESUB`                          | Close sub-interface                                             |
|     29 |              3 | `VARP_SMALL`                     | `VARP_SMALL`                           | Set player variable (small)                                     |
|     30 |              2 | `CAM_SMOOTH_RESET`               | `CAM_SMOOTHRESET`                      | Reset camera smoothly                                           |
|     31 |              8 | `IF_SET_SCROLL_Y`                | `IF_SETSCROLLPOS`                      | Set component scroll position                                   |
|     32 | Variable short | `NPC_INFO_SMALL`                 | `NPC_INFO`                             | NPC update (small)                                              |
|     33 |             15 | `MAP_PROJANIM_HALFSQ`            | `MAP_PROJANIM_HALFSQ`                  | Projectile, half-tile coordinates                               |
|     34 |             15 | `MAP_PROJANIM`                   | `MAP_PROJANIM`                         | Projectile                                                      |
|     35 | Variable short | `UPDATE_CLAN_CHAT`               | `UPDATE_FRIENDCHAT_CHANNEL_FULL`       | Full clan member list                                           |
|     36 |              8 | `IF_SETSPRITE`                   | Unknown                                | Set component sprite                                            |
|     37 | Variable short | `NPC_INFO_LARGE`                 | `NPC_INFO`                             | NPC update (large)                                              |
|     38 |             14 | `SET_INTERFACE_SETTINGS`         | `IF_SETCLICKMASK`                      | Set event mask on a range of child components                   |
|     39 |             17 | `MAP_PROJANIM_SPECIFIC`          | Unknown                                | Projectile (extended zone variant)                              |
|     40 |              1 | `MINIMAP_STATE`                  | `MINIMAP_TOGGLE`                       | Set minimap state                                               |
|     41 |              3 | `UPDATE_ZONE_PARTIAL_FOLLOWS`    | `UPDATE_ZONE_PARTIAL_FOLLOWS`          | Set current zone                                                |
|     42 |              3 | `UPDATE_ZONE_FULL_FOLLOWS`       | `UPDATE_ZONE_FULL_FOLLOWS`             | Set and clear zone                                              |
|     43 |  Variable byte | `MESSAGE_QUICKCHAT_PRIVATE_ECHO` | `MESSAGE_QUICKCHAT_PRIVATE_ECHO`       | Sent private quickchat message                                  |
|     44 |              8 | `IF_SETCOLOUR`                   | `IF_SETCOLOUR`                         | Set component colour                                            |
|     45 |              1 | `PRIVATE_CHAT_FILTER`            | Unknown                                | Set private chat filter                                         |
|     46 |  Variable byte | `SET_INTERACTION`                | `SET_PLAYER_OP`                        | Set player option                                               |
|     47 |              6 | `VARBIT_LARGE`                   | `VARBIT_LARGE`                         | Set bit variable (large)                                        |
|     48 |              5 | `VARC_SMALL`                     | `CLIENT_SETVARC_SMALL`                 | Set client variable (small)                                     |
|     49 |  Variable byte | `CLIENT_SETTINGS_COOKIE`         | `UPDATE_SITESETTINGS`                  | Update site settings cookie                                     |
|     50 |  Variable byte | `IGNORE_LIST_INCREMENTAL`        | Unknown                                | Add or update a single ignore entry                             |
|     51 |  Variable byte | `MESSAGE_QUICKCHAT_CLAN`         | `MESSAGE_QUICKCHAT_FRIENDCHANNEL`      | Clan quickchat message                                          |
|     52 |              9 | `IF_OPENSUB`                     | `IF_OPENSUB`                           | Open sub-interface                                              |
|     53 |  Variable byte | `VARCSTR_SMALL`                  | `CLIENT_SETVARCSTR_SMALL`              | Set client string (small)                                       |
|     54 |             12 | `IF_SETOBJ`                      | `IF_SETOBJ`                            | Show obj on component                                           |
|     55 |  Variable byte | `MESSAGE_PRIVATE`                | `MESSAGE_PRIVATE`                      | Received private message                                        |
|     56 |  Variable byte | `OPEN_URL`                       | `URL_OPEN`                             | Open URL in browser                                             |
|     57 |             12 | `IF_SETANGLE`                    | `IF_SETANGLE`                          | Rotate component model                                          |
|     58 |              0 | `LOGOUT`                         | `LOGOUT`                               | Logout                                                          |
|     59 | Variable short | `UPDATE_ZONE_PARTIAL_ENCLOSED`   | `UPDATE_ZONE_PARTIAL_ENCLOSED`         | Batched zone updates                                            |
|     60 | Variable short | `IF_SETTEXT`                     | `IF_SETTEXT`                           | Set component text                                              |
|     61 |              4 | `MIDI_SONG`                      | `MIDI_SONG`                            | Play song                                                       |
|     62 |              6 | `MIDI_JINGLE`                    | `MIDI_JINGLE`                          | Play jingle                                                     |
|     63 |  Variable byte | `TEXT_COORD`                     | Unknown                                | Text at map coordinate                                          |
|     64 |              3 | `VARBIT_SMALL`                   | `VARBIT_SMALL`                         | Set bit variable (small)                                        |
|     65 |              5 | `NPC_ANIMATION_DIRECT`           | `NPC_ANIM_SPECIFIC`                    | Animate NPC for this player                                     |
|     66 |             10 | `IF_MOVESUB`                     | `IF_MOVESUB`                           | Move sub-interface                                              |
|     67 |  Variable byte | `CLAN_MEMBER_INCREMENTAL`        | `UPDATE_FRIENDCHAT_CHANNEL_SINGLEUSER` | Update single clan member                                       |
|     68 |              4 | `LAST_LOGIN_INFO`                | `LAST_LOGIN_INFO`                      | Last login information                                          |
|     69 | Variable short | `UPDATE_INV_FULL`                | `UPDATE_INV_FULL`                      | Full inventory update                                           |
|     70 | Variable short | `UPDATE_FRIENDLIST`              | `UPDATE_FRIENDLIST`                    | Update friend                                                   |
|     71 |             20 | `GRAND_EXCHANGE_OFFER`           | `UPDATE_STOCKMARKET_SLOT`              | Update Grand Exchange slot                                      |
|     72 | Variable short | `PLAYER_INFO`                    | `PLAYER_INFO`                          | Player update                                                   |
|     73 |              6 | `VARP_LARGE`                     | `VARP_LARGE`                           | Set player variable (large)                                     |
|     74 |              4 | `LOC_ANIM`                       | `LOC_ANIM`                             | Animate loc                                                     |
|     75 |              0 | `RESET_CLIENT_VARPS`             | `RESET_CLIENT_VARCACHE`                | Reset player variables                                          |
|     76 |  Variable byte | `MESSAGE_PRIVATE_ECHO`           | `MESSAGE_PRIVATE_ECHO`                 | Sent private message                                            |
|     77 |             12 | `WIDGETSTRUCT_SETTING`           | `IF_SETTARGETPARAM`                    | Set target param on a range of child components                 |
|     78 |              6 | `IF_SET_SELF_BODY_MODEL`         | Unknown                                | Set component model type 5 (local player)                       |
|     79 |              7 | `OBJ_REVEAL`                     | `OBJ_REVEAL`                           | Reveal ObjStack                                                 |
|     80 |              2 | `LOC_DEL`                        | `LOC_DEL`                              | Delete loc                                                      |
|     81 |              8 | `IF_SETMODEL`                    | `IF_SETMODEL`                          | Show model on component                                         |
|     82 |              0 | `RUN_DIALOG_ABORT_HOOKS`         | `TRIGGER_ONDIALOGABORT`                | Abort open dialog                                               |
|     83 |              7 | `OBJ_COUNT`                      | `OBJ_COUNT`                            | Update ObjStack count                                           |
|     84 |  Variable byte | `MESSAGE_CLAN`                   | `MESSAGE_FRIENDCHANNEL`                | Clan chat message                                               |
|     85 | Variable short | `VARCSTR_LARGE`                  | `CLIENT_SETVARCSTR_LARGE`              | Set client string (large)                                       |
|     86 |             10 | `IF_SETPOSITION`                 | `IF_SETPOSITION`                       | Set component position                                          |
|     87 | Variable short | `RUNCLIENTSCRIPT`                | `RUNCLIENTSCRIPT`                      | Run CS2 script                                                  |
|     88 | Variable short | `REBUILD_REGION`                 | `REBUILD_REGION`                       | Rebuild instanced map                                           |
|     89 |              6 | `IF_SETPLAYER_MODEL_TYPE3`       | Unknown                                | Set component model type 3                                      |
|     90 |             12 | `IF_SET_IDENTITY_KIT_MODEL`      | Unknown                                | Set component model type 7 (identity kit)                       |
|     91 |              2 | `CAM_RESET`                      | `CAM_RESET`                            | Reset camera                                                    |
|     92 |              6 | `SOUND_SYNTH`                    | `SYNTH_SOUND`                          | Play sound                                                      |
|     93 |              5 | `IF_OPENTOP`                     | `IF_SETTOP`                            | Set top-level interface                                         |
|     94 |              3 | `LOC_PREFETCH`                   | `LOC_PREFETCH`                         | Prefetch loc models                                             |
|     95 |              8 | `IF_SETNPC_MODEL_TYPE2`          | `IF_SETNPCHEAD`                        | Show NPC head on component (model type 2)                       |
|     96 |              6 | `MAP_ANIM`                       | `MAP_ANIM`                             | Spot animation on map                                           |
|     97 |              7 | `IF_SETHIDE`                     | `IF_SETHIDE`                           | Hide/show component                                             |
|     98 | Variable short | `REBUILD_NORMAL`                 | `REBUILD_NORMAL`                       | Rebuild map                                                     |
|     99 |  Variable byte | `MESSAGE_GAME`                   | `MESSAGE_GAME`                         | Game message                                                    |
|    100 | Variable short | `UPDATE_INV_PARTIAL`             | `UPDATE_INV_PARTIAL`                   | Partial inventory update                                        |
|    101 |             14 | `LOC_MERGE`                      | Unknown                                | Attach loc to a player (matched by name and length)             |
|    102 |             12 | `HINT_ICON`                      | `HINT_ARROW`                           | Hint arrow                                                      |
|    103 |              0 | `RESET_ENTITY_ANIMATIONS`        | `RESET_ANIMS`                          | Stop all animations                                             |
|    104 |              4 | `LOC_ADD_CHANGE`                 | `LOC_ADD_CHANGE`                       | Add or change loc                                               |
|    105 |  Variable byte | `MESSAGE_QUICKCHAT_PRIVATE`      | `MESSAGE_QUICKCHAT_PRIVATE`            | Received private quickchat message                              |

## Zone protocol

Sub-packets sent inside `UPDATE_ZONE_PARTIAL_ENCLOSED` use the enclosed ID. Sent on their own, they use the standalone
opcode.

| Enclosed ID | Standalone opcode | Standalone length | Name                    |
|------------:|------------------:|------------------:|-------------------------|
|           0 |               104 |                 4 | `LOC_ADD_CHANGE`        |
|           1 |                34 |                15 | `MAP_PROJANIM`          |
|           2 |                13 |                 5 | `OBJ_ADD`               |
|           3 |                63 |     Variable byte | `TEXT_COORD`            |
|           4 |                94 |                 3 | `LOC_PREFETCH`          |
|           5 |                80 |                 2 | `LOC_DEL`               |
|           6 |                33 |                15 | `MAP_PROJANIM_HALFSQ`   |
|           7 |                74 |                 4 | `LOC_ANIM`              |
|           8 |                96 |                 6 | `MAP_ANIM`              |
|           9 |                39 |                17 | `MAP_PROJANIM_SPECIFIC` |
|          10 |                 1 |                 6 | `SOUND_AREA`            |
|          11 |                 3 |                 3 | `OBJ_DEL`               |
|          12 |                83 |                 7 | `OBJ_COUNT`             |
|          13 |                79 |                 7 | `OBJ_REVEAL`            |
|          14 |               101 |                14 | `LOC_MERGE`             |

## Custom protocol

Protocol extensions not present in the original revision 578.

| Opcode | Direction | Length        | Name           | Description                                  |
|-------:|-----------|---------------|----------------|----------------------------------------------|
|     82 | Upstream  | Variable byte | `PHOTO_UPLOAD` | Upload Photo Booth avatar images in chunks   |