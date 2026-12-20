# This fork: hakuX RomM

hakuX RomM adds [RomM](https://github.com/rommapp/romm) to hakuX. Sign in to your RomM server under Settings > RomM, and the Xbox games in your RomM library show up beside the ones in your games folders. A game streams through [RomM-On-Demand](https://github.com/ThePrismSystem/RomM-On-Demand) while you play, so it starts before all of it has arrived.

- It plays `.iso`, `.xiso`, `.cso` and `.cci` images. Zipped games in RomM don't show up.
- What was downloaded stays in a cache, and the next start uses that.
- A game that is both on the device and in RomM shows once, as the local copy.
- hakuX reads a game's title ID and icon from the disc. For a game in RomM it does that when you first start it. Until then you see RomM's cover.
- Saves sync with RomM, for games on the device too. RomM's save comes down before the game starts and the device's save goes up when you quit. When RomM has a save this device hasn't seen, you pick which one to play with; "RomM saves" in a game's menu opens the same choice at any time. The archive is laid out like hakuX's own save exports.
- Savestates stay on the device, because the states of a game share files.
- "Show RomM Streaming Stats" in the RomM settings shows the download speed and how much of the game is cached.

It installs beside hakuX as its own app (`io.github.theprismsystem.hakuxromm`) and checks this repository for updates. Release tags name the hakuX version they are based on, such as `1.3.0-romm.1`. Please don't report problems with this fork to hakuX.

Other apps can start a game in RomM by its file ID, with `romm://<file ID>/<name>` as the address.

To build it, follow [android/README.md](android/README.md) and build the engine before the APK:

```sh
git submodule update --init external/RomM-On-Demand
external/RomM-On-Demand/android/build-libromm.sh arm64-v8a android/romm/sdk
```

`.github/scripts/fetch-deps.sh <folder>` downloads the sources that the core needs in `NC_DEPS`.

# hakuX

hakuX runs original Xbox games on Android (arm64), tuned for Adreno GPUs.

Its core runs the game's x86 code on a JIT (a FEX fork) under a
reimplementation of the Xbox kernel, and draws by decoding the push buffer
the game's own Direct3D sends the NV2A into Vulkan. Audio is the MCPX APU,
ported from xemu.

## hakuX is free

hakuX is free, and always will be. The only official download is
[hakuX's GitHub releases](https://github.com/rfandango/hakuX/releases).

If you paid for hakuX in any way, shape or form, you were scammed. That
includes a store purchase, a subscription, an in-app unlock, a "premium"
build, or an app that repackages it. Ask for a refund wherever you paid, and
get hakuX here for free.

## Requirements

- An arm64 Android device with Vulkan. Custom Turnip drivers can be loaded
  for Adreno GPUs.
- Your own game images (ISO or XISO), dumped from discs you own.

No BIOS, MCPX ROM or hard disk image is needed. hakuX doesn't include any
copyrighted Xbox software.

## Building

See [android/README.md](android/README.md).

## License

hakuX is free software under the GNU General Public License, version 3 or
later ([COPYING](COPYING)): anyone who distributes it, or a work based on it,
must make the complete source available under the same license. The code
ported from xemu (the MCPX APU) and the third-party components keep their
own licenses, listed in [LICENSE](LICENSE) and [licenses/](licenses/).

## Notes

- hakuX is not affiliated with Microsoft.
