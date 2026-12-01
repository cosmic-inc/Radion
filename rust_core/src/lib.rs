use jni::objects::{JClass, JString};
use jni::sys::{jboolean, jstring, JNI_FALSE, JNI_TRUE};
use jni::JNIEnv;

const BLOCKED_DOMAINS: &[&str] = &[
    "doubleclick.net",
    "googlesyndication.com",
    "googleadservices.com",
    "pagead2.googlesyndication.com",
    "adservice.google.com",
    "adnxs.com",
    "taboola.com",
    "outbrain.com",
    "pubmatic.com",
    "rubiconproject.com",
    "openx.net",
    "criteo.com",
    "scorecardresearch.com",
    "quantserve.com",
    "moatads.com",
    "ads-twitter.com",
    "amazon-adsystem.com",
    "ads.yahoo.com",
];

fn url_encode(input: &str) -> String {
    let mut out = String::with_capacity(input.len() * 2);
    for b in input.bytes() {
        match b {
            b'A'..=b'Z' | b'a'..=b'z' | b'0'..=b'9' | b'-' | b'_' | b'.' | b'~' => {
                out.push(b as char);
            }
            b' ' => out.push('+'),
            _ => {
                out.push_str(&format!("%{:02X}", b));
            }
        }
    }
    out
}

fn resolve_url_rust(raw: &str) -> String {
    let trimmed = raw.trim();
    if trimmed.is_empty() {
        return "https://www.google.com".to_string();
    }

    if trimmed.eq_ignore_ascii_case("about:radion") {
        return "resource://android/assets/pages/radion_about.html".to_string();
    }

    // 1. Quickbang shortcuts
    if trimmed.starts_with('!') {
        let mut parts = trimmed.splitn(2, ' ');
        let bang = parts.next().unwrap_or("").to_lowercase();
        let query = parts.next().unwrap_or("").trim();
        let encoded = url_encode(query);
        return match bang.as_str() {
            "!yt" | "!youtube" => format!("https://www.youtube.com/results?search_query={}", encoded),
            "!g" | "!google" => format!("https://www.google.com/search?q={}", encoded),
            "!b" | "!bing" => format!("https://www.bing.com/search?q={}", encoded),
            "!gh" | "!github" => format!("https://github.com/search?q={}", encoded),
            "!w" | "!wiki" => format!("https://en.wikipedia.org/wiki/Special:Search?search={}", encoded),
            "!ddg" => format!("https://duckduckgo.com/?q={}", encoded),
            "!r" | "!reddit" => format!("https://www.reddit.com/search/?q={}", encoded),
            _ => format!("https://www.google.com/search?q={}", url_encode(trimmed)),
        };
    }

    // 2. Popular direct aliases
    match trimmed.to_lowercase().as_str() {
        "google" | "google.com" => return "https://www.google.com".to_string(),
        "youtube" | "youtube.com" => return "https://www.youtube.com".to_string(),
        "github" | "github.com" => return "https://github.com".to_string(),
        "wikipedia" | "wikipedia.org" => return "https://www.wikipedia.org".to_string(),
        "reddit" | "reddit.com" => return "https://www.reddit.com".to_string(),
        "netflix" | "netflix.com" => return "https://www.netflix.com".to_string(),
        "bing" | "bing.com" => return "https://www.bing.com".to_string(),
        _ => {}
    }

    // 3. Protocol handling + HTTPS upgrade (except local dev hosts)
    let lower = trimmed.to_lowercase();
    if lower.starts_with("http://") {
        let rest = &trimmed[7..];
        let host = rest.split('/').next().unwrap_or("").split(':').next().unwrap_or("");
        if host == "localhost" || host == "127.0.0.1" || host.starts_with("192.168.") {
            return trimmed.to_string();
        }
        return format!("https://{}", rest);
    }

    if lower.starts_with("https://") || lower.starts_with("about:") || lower.starts_with("resource://") {
        return trimmed.to_string();
    }

    // 4. Domain heuristic: contains '.' without spaces
    if trimmed.contains('.')
        && !trimmed.contains(' ')
        && !trimmed.starts_with('.')
        && !trimmed.ends_with('.')
    {
        return format!("https://{}", trimmed);
    }

    // 5. Fallback to Google Search
    format!("https://www.google.com/search?q={}", url_encode(trimmed))
}

fn should_block_rust(url: &str) -> bool {
    let lower = url.to_lowercase();
    if !lower.starts_with("http://") && !lower.starts_with("https://") {
        return false;
    }
    let after_scheme = if let Some(idx) = lower.find("://") {
        &lower[idx + 3..]
    } else {
        &lower
    };
    let host = after_scheme.split('/').next().unwrap_or("").split(':').next().unwrap_or("");

    for domain in BLOCKED_DOMAINS {
        if host == *domain || host.ends_with(&format!(".{}", domain)) {
            return true;
        }
    }
    false
}

#[no_mangle]
pub extern "system" fn Java_org_helium_tv_browser_core_RadionRustCore_nativeResolveUrl<'local>(
    mut env: JNIEnv<'local>,
    _class: JClass<'local>,
    input: JString<'local>,
) -> jstring {
    let input_str: String = env
        .get_string(&input)
        .map(|s| s.into())
        .unwrap_or_default();
    let resolved = resolve_url_rust(&input_str);
    env.new_string(resolved)
        .map(|s| s.into_raw())
        .unwrap_or(std::ptr::null_mut())
}

#[no_mangle]
pub extern "system" fn Java_org_helium_tv_browser_core_RadionRustCore_nativeShouldBlockUrl<'local>(
    mut env: JNIEnv<'local>,
    _class: JClass<'local>,
    url: JString<'local>,
) -> jboolean {
    let url_str: String = env
        .get_string(&url)
        .map(|s| s.into())
        .unwrap_or_default();
    if should_block_rust(&url_str) {
        JNI_TRUE
    } else {
        JNI_FALSE
    }
}

#[no_mangle]
pub extern "system" fn Java_org_helium_tv_browser_core_RadionRustCore_nativeEngineInfo<'local>(
    env: JNIEnv<'local>,
    _class: JClass<'local>,
) -> jstring {
    env.new_string("Radion Rust Core v0.1.2 (Native JNI)")
        .map(|s| s.into_raw())
        .unwrap_or(std::ptr::null_mut())
}
