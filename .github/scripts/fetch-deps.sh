#!/usr/bin/env bash
# Fetches the sources the native core is built with into a folder (CMake's NC_DEPS), at the revisions
# that android/README.md lists. What is there already stays.
#
# Usage: fetch-deps.sh <folder>
set -euo pipefail

repo="$(cd "$(dirname "${BASH_SOURCE[0]}")/../.." && pwd)"
mkdir -p "${1:?Usage: fetch-deps.sh <folder>}"
cd "$1"

# get <folder> <repository> <tag or full commit>
get() {
  [[ -e "$1/.git" ]] && return
  git init -q "$1"
  git -C "$1" fetch -q --depth 1 "$2" "$3"
  git -C "$1" checkout -q FETCH_HEAD
  git -C "$1" submodule update -q --init --recursive --depth 1
}

get volk https://github.com/zeux/volk.git refs/tags/1.4.304
get glslang https://github.com/KhronosGroup/glslang.git refs/tags/16.1.0
get spirv_reflect https://github.com/KhronosGroup/SPIRV-Reflect.git refs/tags/vulkan-sdk-1.4.328.0
get vma https://github.com/GPUOpen-LibrariesAndSDKs/VulkanMemoryAllocator.git refs/tags/v3.3.0
get SDL3 https://github.com/libsdl-org/SDL.git refs/tags/release-3.4.18
get libslirp https://gitlab.freedesktop.org/slirp/libslirp.git 26be815b86e8d49add8c9a8b320239b9594ff03d
get root/subprojects/nv2a_vsh_cpu https://github.com/xemu-project/nv2a_vsh_cpu.git \
  561fe80da57a881f89000256b459440c0178a7ce
if [[ ! -e adrenotools/.git ]]; then
  get adrenotools https://github.com/bylaws/libadrenotools.git 8fae8ce254dfc1344527e05301e43f37dea2df80
  git -C adrenotools apply "$repo/tools/native/adrenotools-kgsl-context-priority.patch"
fi
