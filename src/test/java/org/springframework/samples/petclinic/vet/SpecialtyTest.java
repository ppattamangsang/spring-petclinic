/*
 * Copyright 2012-2025 the original author or authors.
 *
 * Licensed under the Apache License, Version 2.0 (the "License");
 * you may not use this file except in compliance with the License.
 * You may obtain a copy of the License at
 *
 *      https://www.apache.org/licenses/LICENSE-2.0
 *
 * Unless required by applicable law or agreed to in writing, software
 * distributed under the License is distributed on an "AS IS" BASIS,
 * WITHOUT WARRANTIES OR CONDITIONS OF ANY KIND, either express or implied.
 * See the License for the specific language governing permissions and
 * limitations under the License.
 */

package org.springframework.samples.petclinic.vet;

import static org.assertj.core.api.Assertions.assertThat;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.samples.petclinic.model.NamedEntity;

/**
 * Unit tests for {@link Specialty}.
 */
class SpecialtyTest {

	@Test
	@DisplayName("new specialty has no id and no name and is new")
	void newSpecialtyHasDefaults() {
		Specialty specialty = new Specialty();

		assertThat(specialty.getId()).isNull();
		assertThat(specialty.getName()).isNull();
		assertThat(specialty.isNew()).isTrue();
	}

	@Test
	@DisplayName("specialty is a NamedEntity")
	void specialtyIsNamedEntity() {
		assertThat(new Specialty()).isInstanceOf(NamedEntity.class);
	}

	@Test
	@DisplayName("name can be set and read")
	void setAndGetName() {
		Specialty specialty = new Specialty();
		specialty.setName("radiology");

		assertThat(specialty.getName()).isEqualTo("radiology");
	}

	@Test
	@DisplayName("id can be set and specialty is no longer new")
	void setAndGetId() {
		Specialty specialty = new Specialty();
		specialty.setId(1);

		assertThat(specialty.getId()).isEqualTo(1);
		assertThat(specialty.isNew()).isFalse();
	}

	@Test
	@DisplayName("toString returns the name")
	void toStringReturnsName() {
		Specialty specialty = new Specialty();
		specialty.setName("surgery");

		assertThat(specialty).hasToString("surgery");
	}

}
