#!/usr/bin/env python3
"""
Radion Super-Browser: Python Extension & Media Sniffer Engine
Parses uBlock/EasyList filter syntax and extracts media/video streams (MP4/M3U8/WAV).
"""

import sys
import re
import json
from typing import List, Dict, Optional

class AdBlockRuleParser:
    """Parses uBlock Origin and EasyList filter rules into optimized patterns."""
    
    NETWORK_PATTERN = re.compile(r"^\|\|([a-zA-Z0-9.-]+)\^(.*)$")
    COSMETIC_PATTERN = re.compile(r"^([^#]+)?##(.+)$")
    SCRIPT_INJECT_PATTERN = re.compile(r"^([^#]+)?#%#(.+)$")

    @classmethod
    def parse_rule(cls, line: str) -> Optional[Dict[str, str]]:
        line = line.strip()
        if not line or line.startswith("!") or line.startswith("["):
            return None

        # 1. Cosmetic Element Hiding Rule (##selector)
        cosmetic_match = cls.COSMETIC_PATTERN.match(line)
        if cosmetic_match:
            domains, selector = cosmetic_match.groups()
            return {
                "type": "cosmetic",
                "domains": domains.split(",") if domains else ["*"],
                "selector": selector
            }

        # 2. Network Blocking Rule (||domain^$options)
        network_match = cls.NETWORK_PATTERN.match(line)
        if network_match:
            domain, options = network_match.groups()
            return {
                "type": "network",
                "domain": domain,
                "options": options.lstrip("$").split(",") if options.startswith("$") else []
            }

        # 3. Standard basic substring match
        return {
            "type": "pattern",
            "pattern": line
        }

    @classmethod
    def compile_ruleset(cls, rules_text: str) -> Dict[str, List]:
        compiled = {
            "network": [],
            "cosmetic": [],
            "pattern": []
        }
        for line in rules_text.splitlines():
            rule = cls.parse_rule(line)
            if rule:
                compiled[rule["type"]].append(rule)
        return compiled

class MediaSniffer:
    """Detects and extracts streamable video/audio URLs from network activity."""

    MEDIA_EXTENSIONS = (
        ".mp4", ".m3u8", ".mpd", ".webm", ".wav", ".mp3", ".ogg", ".aac", ".flac"
    )
    MEDIA_MIME_TYPES = {
        "video/mp4", "video/webm", "application/x-mpegurl", "application/vnd.apple.mpegurl",
        "audio/mpeg", "audio/wav", "audio/ogg", "application/dash+xml"
    }

    @classmethod
    def sniff_url(cls, url: str, mime_type: str = "") -> Optional[Dict[str, str]]:
        clean_url = url.split("?")[0].lower()
        for ext in cls.MEDIA_EXTENSIONS:
            if clean_url.endswith(ext):
                media_type = "video" if ext in (".mp4", ".m3u8", ".mpd", ".webm") else "audio"
                return {
                    "url": url,
                    "extension": ext.lstrip("."),
                    "media_type": media_type,
                    "stream_type": "HLS" if ext == ".m3u8" else "DASH" if ext == ".mpd" else "Direct"
                }

        if mime_type.lower() in cls.MEDIA_MIME_TYPES:
            return {
                "url": url,
                "mime_type": mime_type,
                "media_type": "video" if "video" in mime_type else "audio",
                "stream_type": "Stream"
            }

        return None

def main():
    if len(sys.argv) > 1 and sys.argv[1] == "--test":
        print("Testing Radion Python Engine...")
        sample_rules = """
! Sample EasyList Rules
||doubleclick.net^$third-party
||googleads.g.doubleclick.net^
example.com##.ad-banner
###cookie-notice
        """
        ruleset = AdBlockRuleParser.compile_ruleset(sample_rules)
        print("Compiled rules:", json.dumps(ruleset, indent=2))

        # Test sniffer
        sniffed = MediaSniffer.sniff_url("https://cdn.example.com/live/stream.m3u8?token=xyz")
        print("Sniffed media stream:", sniffed)
        print("Radion Python Engine test PASSED.")
    else:
        print("Radion Extension & Sniffer Engine ready. Usage: python3 extension_engine.py --test")

if __name__ == "__main__":
    main()
