package com.heroku.repository;

import java.io.IOException;

// 例外處理
@FunctionalInterface
public interface IOSupplier<V> {
    V get() throws IOException;
}
