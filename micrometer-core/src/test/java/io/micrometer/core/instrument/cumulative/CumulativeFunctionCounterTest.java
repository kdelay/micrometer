/*
 * Copyright 2026 VMware, Inc.
 *
 * Licensed under the Apache License, Version 2.0 (the "License");
 * you may not use this file except in compliance with the License.
 * You may obtain a copy of the License at
 *
 * https://www.apache.org/licenses/LICENSE-2.0
 *
 * Unless required by applicable law or agreed to in writing, software
 * distributed under the License is distributed on an "AS IS" BASIS,
 * WITHOUT WARRANTIES OR CONDITIONS OF ANY KIND, either express or implied.
 * See the License for the specific language governing permissions and
 * limitations under the License.
 */
package io.micrometer.core.instrument.cumulative;

import io.micrometer.core.Issue;
import io.micrometer.core.instrument.Meter;
import io.micrometer.core.instrument.Tags;
import org.junit.jupiter.api.Test;

import java.util.concurrent.atomic.AtomicBoolean;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatCode;

/**
 * Tests for {@link CumulativeFunctionCounter}.
 */
class CumulativeFunctionCounterTest {

    @Issue("#7916")
    @Test
    void countWhenCountFunctionThrowsShouldReturnLastValue() {
        Meter.Id id = new Meter.Id("my.counter", Tags.empty(), null, null, Meter.Type.COUNTER);
        AtomicBoolean fail = new AtomicBoolean();
        CumulativeFunctionCounter<Object> counter = new CumulativeFunctionCounter<>(id, new Object(), (o) -> {
            if (fail.get()) {
                throw new RuntimeException("boom");
            }
            return 1d;
        });

        assertThat(counter.count()).isEqualTo(1d);

        fail.set(true);
        assertThatCode(counter::count).doesNotThrowAnyException();
        assertThat(counter.count()).isEqualTo(1d);
    }

}
