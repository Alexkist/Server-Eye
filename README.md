# Overview
Server Eye is a mod designed for NeoForge and Fabric, giving Server Owner's the ability to blacklist certian mods they do not want to have on there Server via there `modId`.

## How does this work?
**Once a Player connects to your Server, the Client will send the Player's Mod list to the Server**, which will the be compared to the Blacklist set in `server_eye-common.toml`. **If a `modId` matches, the Player will be kicked from the Server**, with them being asked to remove the Mod.

## Best use-case
### I personally recommend doing this, it works very well.
**The best use case for Server Eye by far is if your Server has a Modpkack!** Just add Server Eye to your Modpack, and done. Players now do not need to install it manually.

Then, simply edit Server Eye's Config (`server_eye.json`) to fit your needs.

## Heads up!
**I made Server Eye for my own Server, and published it in the hopes people may find it useful.** I will maintain the Project to the best of my abilities.

# Configuration
You can find Server Eye's Config under `Files` > `Config` > `server_eye.json`

<details>
<summary>Blacklisting Mods</summary>

## `blacklistedMods`
`blacklistedMods` is a list of `modIds` that you do not want your Players to use on your Server. 
```toml
# This is how you add modIds
blacklistedMods = ["freecam", "xray"]
```

## Where can I find a modId?
**On Forge and NeoForge, you have an inbuild Mod Menu**, just click on "Mods", and it will show a list of all Mods you currently have installed. You can click on any Mod listed within the Menu.

**Right below the Mod'ss Version, you should be able to find something that says "ModID".** A Mod's ID is always lowercase, so it should not be hard to find. You can see an example below.

![Mod List view](https://cdn.modrinth.com/data/cached_images/d65a33f3117bc45fba915b618931790dae3e6ec1_0.webp)

This Screenshot was taken on NeoForge 1.21.1

</details>

<details>
<summary>Whitelisting Players</summary>

## `whitelistedPlayers`
`whitelistedPlayers` is a list of Players which will skip all Mod checks by Server Eye.
```toml
# This is how you add Players
whitelistedPlayers = ["Player1", "Player2"]
```
</details>

<details>
<summary>timeoutSeconds</summary>

## `timeoutSeconds`
**`timeoutSeconds` is the duration where Server Eye waits for the Client to send its Mod list.** If the Mod list is not send in the specified duration, the Player will be kicked for timing out.

**You can disable the timeout system by setting `timeoutSeconds` to `0`**
</details>

<details>
<summary>"logOnly" Mode</summary>

## `logOnly`
`logOnly` will disable Players being kicked from the Server. If a Player joins with a Blacklisted Mod, it will only be logged in the Console.
</details>

# Commands
Server Eye has a few simple Commands, which can be accessed via `/server_eye`.

Server Eye Versions above 1.5 are also [LuckPerms](https://modrinth.com/plugin/luckperms) compatible!

<details>
<summary>viewMods</summary>

## `/server_eye viewMods`
The `/server_eye viewMods` Command allows you to see all the Mods a Player currently has installed, once the Player has sent there Modlist.

</details>

<details>
<summary>reload</summary>

## `/server_eye reload`
The `/server_eye reload` Command will reload Server Eye's Config File, so you do not have to restart the Server when changing the Config.

**The Command is not availible for NeoForge Versions below 2.0.**

</details>

<details>
<summary>LuckPerms Integration</summary>

### LuckPerms Integration
**LuckPerms Integration is availible for Server Eye version 1.5 and above!**

### Giving Permissions (Web-Panel)
Giving Permissions for a Player or Role within LuckPerms is quite simple, go to a Player or Role you would like edit Command Permissions for, go to the Bottom of the Page, select `Permission` and type "server_eye" in the Textfield.

**Server Eye's Permission Nodes start with its modId (`server_eye`)**, check below for all Permission Node names and to what Commands they give access

**Permission Nodes**
- `server_eye.mods` - Gives access to the `viewMods` sub-command
- `server_eye.reload` - Gives access to the `reload` sub-command (Forge Only)

**DO NOT USE `command.server_eye.viewmods` OR `command.server_eye.reload`!** These are the Commands itself, and will not update the Permission Nodes. **Use `server_eye.mods` and `server_eye.reload`**

</details>

# Q&A
### Fabric Support?
**Server Eye as of version 2.0, has Fabric Support for 1.21.1.** If you want an alternative for 1.20.1, I personally recommend using [ClientID](https://modrinth.com/plugin/client-id)!

### Can you port this to Minecraft ...
**I do not have plans to port Server Eye to any other versions, except the ones currently supported.** However, I may port Server Eye to 1.21.11 and 26.1.

### Is this Server-Side only?
**No, for Server Eye to work properly, it has to be installed on both sides.** You can find more details below.

### Can you make this a Plugin?
**I could, but I do not plans to.** Even if there are methoods to do so without the Client-side of Server Eye, they are not as reliable as a Plugin Mod pair.

Maybe I'll make a Pumpkin Plugin for Server Eye if its possible.

### Is Server Eye reliable?
**Yes, Server Eye should be reliable in most cases.** But ofcourse, there are bypasses for mods like this.

# Links
[![github](https://cdn.jsdelivr.net/npm/@intergrav/devins-badges@3/assets/compact/available/github_46h.png)](https://github.com/Alexkist/Server-Eye)
[![ghpages](https://cdn.jsdelivr.net/npm/@intergrav/devins-badges@3/assets/compact/documentation/ghpages_46h.png)](https://github.com/Alexkist/Server-Eye/wiki)