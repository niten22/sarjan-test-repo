package com.example.shop;

import java.io.InputStream;
import org.yaml.snakeyaml.LoaderOptions;
import org.yaml.snakeyaml.Yaml;
import org.yaml.snakeyaml.constructor.Constructor;

final class ConfigLoader {
    private ConfigLoader() {}

    static AppConfig load(InputStream in) {
        return new Yaml(new Constructor(AppConfig.class, new LoaderOptions())).load(in);
    }
}
