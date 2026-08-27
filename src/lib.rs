use jni::JNIEnv;
use jni::objects::{JClass, JString};
use jni::sys::jstring;

/// Called from Kotlin: com.example.rustandroid.MainActivity.greeting(String): String
#[no_mangle]
pub extern "system" fn Java_com_example_rustandroid_MainActivity_greeting<'local>(
    mut env: JNIEnv<'local>,
    _class: JClass<'local>,
    input: JString<'local>,
) -> jstring {
    let input: String = env
        .get_string(&input)
        .expect("invalid string")
        .into();
    let output = format!("سلام {}! Hello from Rust 🦀", input);
    let output = env.new_string(output).expect("couldn't create string");
    output.into_raw()
}

/// Simple add function for testing (not exposed to JNI, just for Rust unit tests)
pub fn add(a: i32, b: i32) -> i32 {
    a + b
}

#[cfg(test)]
mod tests {
    use super::*;
    #[test]
    fn test_add() {
        assert_eq!(add(2, 3), 5);
    }
}
