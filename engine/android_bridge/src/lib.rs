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

        let format = archive.format_name();
        let tree = archive.build_tree();
        let entries = archive.entries();

        let files: Vec<_> = entries.iter()
            .filter(|e| !e.is_dir)
            .collect();

        let total = files.len();
        let identified = files.iter()
            .filter(|e| e.name.is_some())
            .count();

        let unidentified = total - identified;

        let root = Path::new(&output);
        std::fs::create_dir_all(root)
            .map_err(|e| e.to_string())?;

        let mut extracted = 0usize;
        let mut errors = 0usize;
        let mut orphan_id = 0usize;
        let mut report = Vec::new();

        for entry in files {
            let relative = match &entry.name {
                Some(name) => name.clone(),
                None => {
                    if report.len() < 25 {
                        report.push(format!(
                            "Hash: {:?} | Tamanho: {} bytes",
                            entry.key, entry.size
                        ));
                    }

                    let name = format!(
                        "_orphans/{:016x}.bin",
                        orphan_id
                    );
                    orphan_id += 1;
                    name
                }
            };

            let relative_path = Path::new(&relative);

            if relative_path.components().any(|c| {
                !matches!(c, Component::Normal(_))
            }) {
                errors += 1;
                continue;
            }

            let data = match archive.read(entry.key) {
                Ok(data) => data,
                Err(_) => {
                    errors += 1;
                    continue;
                }
            };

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

            extracted += 1;
        }

        let mut message = format!(
            "DIAGNOSTICO DA EXTRACAO\n\n\
             Formato: {}\n\
             Diretorios encontrados: {}\n\
             Total de arquivos: {}\n\
             Caminhos recuperados: {}\n\
             Arquivos sem identificacao: {}\n\
             Arquivos extraidos: {}\n\
             Erros: {}\n\
             Pendencias na arvore: {}\n\
             \nArquivos sem nome (amostra):\n",
            format,
            tree.dirs.len(),
            total,
            identified,
            unidentified,
            extracted,
            errors,
            tree.unresolved
        );

        if report.is_empty() {
            message.push_str("Nenhum arquivo sem identificacao.");
        } else {
            message.push_str(&report.join("\n"));
        }

        Ok(message)
    })();

    let message = result.unwrap_or_else(|e| format!("Erro: {e}"));

    env.new_string(message)
        .map(|s| s.into_raw())
        .unwrap_or(std::ptr::null_mut())
}
