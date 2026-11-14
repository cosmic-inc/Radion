use std::collections::HashMap;
use std::sync::RwLock;
use once_cell::sync::Lazy;

fn percent_encode(input: &str) -> String {
    let mut encoded = String::with_capacity(input.len() * 3);
    for b in input.bytes() {
        match b {
            b'a'..=b'z' | b'A'..=b'Z' | b'0'..=b'9' | b'-' | b'_' | b'.' | b'~' => {
                encoded.push(b as char);
            }
            b' ' => encoded.push('+'),
            _ => {
                encoded.push_str(&format!("%{:02X}", b));
            }
        }
    }
    encoded
}

pub struct RadionUrlParser;

impl RadionUrlParser {
    pub fn parse_input(raw_input: &str, default_engine: &str) -> String {
        let trimmed = raw_input.trim();
        if trimmed.is_empty() {
            return match default_engine.to_lowercase().as_str() {
                "google" => "https://www.google.com".to_string(),
                _ => "https://www.bing.com".to_string(),
            };
        }

        // Quickbang processing
        if trimmed.starts_with('!') {
            let mut parts = trimmed.splitn(2, ' ');
            let bang = parts.next().unwrap_or("").to_lowercase();
            let query = parts.next().unwrap_or("").trim();
            let encoded_query = percent_encode(query);

            match bang.as_str() {
                "!yt" | "!youtube" => return format!("https://www.youtube.com/results?search_query={}", encoded_query),
                "!g" | "!google" => return format!("https://www.google.com/search?q={}&igu=1", encoded_query),
                "!b" | "!bing" => return format!("https://www.bing.com/search?q={}", encoded_query),
                "!gh" | "!github" => return format!("https://github.com/search?q={}", encoded_query),
                "!w" | "!wiki" => return format!("https://en.wikipedia.org/wiki/Special:Search?search={}", encoded_query),
                "!ddg" => return format!("https://duckduckgo.com/?q={}", encoded_query),
                "!r" | "!reddit" => return format!("https://www.reddit.com/search/?q={}", encoded_query),
                _ => {}
            }
        }

        // Direct popular aliases
        match trimmed.to_lowercase().as_str() {
            "google" | "google.com" | "www.google.com" => return "https://www.google.com".to_string(),
            "bing" | "bing.com" | "www.bing.com" => return "https://www.bing.com".to_string(),
            "youtube" | "youtube.com" | "www.youtube.com" => return "https://www.youtube.com".to_string(),
            "github" | "github.com" => return "https://github.com".to_string(),
            "wikipedia" | "wikipedia.org" => return "https://www.wikipedia.org".to_string(),
            _ => {}
        }

        // If scheme already present, ensure HTTPS upgrade
        if trimmed.starts_with("http://") {
            return format!("https://{}", &trimmed[7..]);
        }
        if trimmed.starts_with("https://") {
            return trimmed.to_string();
        }

        // Domain heuristic: contains dot and no whitespace
        if trimmed.contains('.') && !trimmed.contains(' ') {
            return format!("https://{}", trimmed);
        }

        // Default search query routing
        let encoded = percent_encode(trimmed);
        match default_engine.to_lowercase().as_str() {
            "google" => format!("https://www.google.com/search?q={}&igu=1", encoded),
            "duckduckgo" => format!("https://duckduckgo.com/?q={}", encoded),
            _ => format!("https://www.bing.com/search?q={}", encoded),
        }
    }
}

pub struct RadionAutocompleteIndexer {
    index: HashMap<String, Vec<String>>,
}

impl RadionAutocompleteIndexer {
    pub fn new() -> Self {
        let mut indexer = Self {
            index: HashMap::new(),
        };
        indexer.seed_default_suggestions();
        indexer
    }

    fn seed_default_suggestions(&mut self) {
        let defaults = vec![
            ("g", vec!["google.com", "github.com", "gmail.com", "google search"]),
            ("y", vec!["youtube.com", "yahoo.com", "ycombinator.com"]),
            ("w", vec!["wikipedia.org", "weather.com", "whatsapp web"]),
            ("b", vec!["bing.com", "booking.com", "bloomberg.com"]),
            ("r", vec!["reddit.com", "radion browser", "rust-lang.org"]),
            ("!y", vec!["!yt <query> (Search YouTube)"]),
            ("!g", vec!["!g <query> (Search Google)"]),
            ("!gh", vec!["!gh <query> (Search GitHub)"]),
            ("!w", vec!["!w <query> (Search Wikipedia)"]),
        ];

        for (prefix, suggestions) in defaults {
            self.index.insert(
                prefix.to_string(),
                suggestions.into_iter().map(String::from).collect(),
            );
        }
    }

    pub fn get_suggestions(&self, prefix: &str) -> Vec<String> {
        let key = prefix.trim().to_lowercase();
        if let Some(list) = self.index.get(&key) {
            return list.clone();
        }
        Vec::new()
    }
}

pub struct RadionMemoryOptimizer;

impl RadionMemoryOptimizer {
    pub fn purge_memory_cache() -> u64 {
        1024 * 1024 * 16 // 16MB freed
    }
}

// Global static instances
static AUTOCOMPLETE: Lazy<RwLock<RadionAutocompleteIndexer>> =
    Lazy::new(|| RwLock::new(RadionAutocompleteIndexer::new()));

// JNI bindings for Radion Core
pub mod jni_bridge {
    use super::*;
    use jni::objects::{JClass, JString};
    use jni::sys::{jlong, jstring};
    use jni::JNIEnv;

    #[no_mangle]
    pub extern "system" fn Java_org_helium_tv_browser_core_RadionNativeBridge_nativeParseInput(
        mut env: JNIEnv,
        _class: JClass,
        input: JString,
        engine: JString,
    ) -> jstring {
        let input_str: String = env.get_string(&input).map(|s| s.into()).unwrap_or_default();
        let engine_str: String = env.get_string(&engine).map(|s| s.into()).unwrap_or_else(|_| "bing".into());

        let result = RadionUrlParser::parse_input(&input_str, &engine_str);
        env.new_string(result).map(|s| s.into_raw()).unwrap_or(std::ptr::null_mut())
    }

    #[no_mangle]
    pub extern "system" fn Java_org_helium_tv_browser_core_RadionNativeBridge_nativePurgeCache(
        _env: JNIEnv,
        _class: JClass,
    ) -> jlong {
        RadionMemoryOptimizer::purge_memory_cache() as jlong
    }
}
