use jni::objects::{JByteBuffer, JClass};
use jni::sys::{jint, jlong, jlongArray};
use jni::JNIEnv;
use std::collections::HashMap;
use std::sync::atomic::{AtomicI64, Ordering};
use std::sync::{LazyLock, Mutex};

const RUNTIME_VERSION: jint = 1;

/// A per-Level native context for the light propagation engine.
/// Owned by the native side; Java only ever sees the opaque handle.
pub struct LightContext {
    sections: HashMap<jint, Section>,
}

impl Default for LightContext {
    fn default() -> Self {
        Self { sections: HashMap::new() }
    }
}

struct Section {
    light: Box<[u8]>,
    opacity: Box<[u8]>,
    emission: Box<[u8]>,
}

impl Default for Section {
    fn default() -> Self {
        Self {
            light: vec![0u8; 2048].into_boxed_slice(),
            opacity: vec![0u8; 4096].into_boxed_slice(),
            emission: vec![0u8; 4096].into_boxed_slice(),
        }
    }
}

static CONTEXTS: LazyLock<Mutex<HashMap<jlong, LightContext>>> =
    LazyLock::new(|| Mutex::new(HashMap::new()));

fn lock_contexts() -> &'static Mutex<HashMap<jlong, LightContext>> {
    &CONTEXTS
}

fn next_context_id() -> jlong {
    static COUNTER: AtomicI64 = AtomicI64::new(1);
    COUNTER.fetch_add(1, Ordering::Relaxed)
}

#[no_mangle]
pub extern "system" fn Java_me_earthme_isotope_nativeruntime_NativeRuntime_nativeVersion(_env: JNIEnv, _class: JClass) -> jint {
    RUNTIME_VERSION
}

#[no_mangle]
pub extern "system" fn Java_me_earthme_isotope_nativeruntime_NativeRuntime_nativeLightCreateContext(_env: JNIEnv, _class: JClass) -> jlong {
    let id = next_context_id();
    let mut contexts = lock_contexts().lock().unwrap();
    contexts.insert(id, LightContext::default());
    id
}

#[no_mangle]
pub extern "system" fn Java_me_earthme_isotope_nativeruntime_NativeRuntime_nativeLightDestroyContext(
    _env: JNIEnv,
    _class: JClass,
    context: jlong,
) {
    let mut contexts = lock_contexts().lock().unwrap();
    contexts.remove(&context);
}

/// Skeleton: symbol wiring only. Real propagation lands in M1+.
#[no_mangle]
pub extern "system" fn Java_me_earthme_isotope_nativeruntime_NativeRuntime_nativeLightBlockUpdateTick(
    _env: JNIEnv,
    _class: JClass,
    context: jlong,
    _section_count: jint,
    _section_keys: JByteBuffer,
    _nibble_snapshots: JByteBuffer,
    _check_nodes: jlongArray,
    _check_node_count: jint,
    _next_check_nodes: jlongArray,
) -> jint {
    let contexts = lock_contexts().lock().unwrap();
    if !contexts.contains_key(&context) {
        return 0;
    }
    drop(contexts);
    0
}