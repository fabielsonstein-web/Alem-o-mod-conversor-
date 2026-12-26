use jni::objects::{JClass, JString};
use jni::sys::jstring;
use jni::JNIEnv;
use std::path::{Component, Path};

#[no_mangle]
pub extern "system" fn Java_br_com_alemao_modconverter_MainActivity_extractScs(
    mut env: JNIEnv,
    _class: JClass,
    input: JString,
    output: JString,
) -> jstring {
    let result = (|| -> Result<String, String> {
        let input: String = env.get_string(&input)
            .map_err(|e| e.to_string())?.into();
        let output: String = env.get_string(&output)
            .map_err(|e| e.to_string())?.into();

        let mut archive = scs_tool::Archive::open(&input)
            .map_err(|e| e.to_string())?;

        archive.build_tree();
        let entries = archive.entries();
        let root = Path::new(&output);
        std::fs::create_dir_all(root).map_err(|e| e.to_string())?;

        let mut count = 0usize;
        let mut errors = 0usize;

        for entry in entries.iter().filter(|e| !e.is_dir) {
            let data = match archive.read(entry.key) {
                Ok(data) => data,
                Err(_) => {
                    errors += 1;
                    continue;
                }
            };

            let relative = entry.name.clone()
                .unwrap_or_else(|| format!("_orphans/{count:016x}.bin"));

            let relative_path = Path::new(&relative);

            if relative_path.components().any(|c| {
                !matches!(c, Component::Normal(_))
            }) {
                errors += 1;
                continue;
            }

            let destination = root.join(relative_path);

            if let Some(parent) = destination.parent() {
                if std::fs::create_dir_all(parent).is_err() {
                    errors += 1;
                    continue;
                }
            }

            if std::fs::write(destination, data).is_err() {
                errors += 1;
                continue;
            }

            count += 1;
        }

        Ok(format!(
            "Extração concluída!\nArquivos extraídos: {count}\nErros: {errors}"
        ))
    })();

    let message = result.unwrap_or_else(|e| format!("Erro: {e}"));

    env.new_string(message)
        .map(|s| s.into_raw())
        .unwrap_or(std::ptr::null_mut())
}
