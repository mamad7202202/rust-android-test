use jni::objects::{JClass, JLongArray};
use jni::sys::jlong;
use jni::JNIEnv;

/// Sum expense amounts from the Android app, saturating instead of overflowing.
pub fn sum_expenses(amounts: &[i64]) -> i64 {
    amounts.iter().copied().fold(0, i64::saturating_add)
}

/// Called from Kotlin: com.example.rustandroid.MainActivity.sumExpenses(LongArray): Long
#[no_mangle]
pub extern "system" fn Java_com_example_rustandroid_MainActivity_sumExpenses<'local>(
    env: JNIEnv<'local>,
    _class: JClass<'local>,
    amounts: JLongArray<'local>,
) -> jlong {
    let length = env
        .get_array_length(&amounts)
        .expect("could not read expense count") as usize;
    let mut values = vec![0; length];
    env.get_long_array_region(&amounts, 0, &mut values)
        .expect("could not read expense amounts");
    sum_expenses(&values)
}

#[cfg(test)]
mod tests {
    use super::*;

    #[test]
    fn sums_expense_amounts() {
        assert_eq!(sum_expenses(&[1200, 3400, 500]), 5100);
    }

    #[test]
    fn empty_expense_list_has_zero_total() {
        assert_eq!(sum_expenses(&[]), 0);
    }

    #[test]
    fn total_saturates_instead_of_overflowing() {
        assert_eq!(sum_expenses(&[i64::MAX, 1]), i64::MAX);
    }
}
