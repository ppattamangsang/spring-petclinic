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
package org.springframework.samples.petclinic.owner;

import static org.assertj.core.api.Assertions.assertThat;

import java.time.LocalDate;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

/**
 * Unit tests for {@link Pet}.
 */
class PetTest {

	private Pet pet;

	@BeforeEach
	void setUp() {
		pet = new Pet();
	}

	@Test
	@DisplayName("new pet has no birth date, no type and no visits")
	void newPetDefaults() {
		assertThat(pet.getBirthDate()).isNull();
		assertThat(pet.getType()).isNull();
		assertThat(pet.getVisits()).isEmpty();
	}

	@Test
	@DisplayName("setBirthDate stores the value")
	void setBirthDate() {
		LocalDate date = LocalDate.of(2020, 5, 17);

		pet.setBirthDate(date);

		assertThat(pet.getBirthDate()).isEqualTo(date);
	}

	@Test
	@DisplayName("setBirthDate accepts null")
	void setBirthDateNull() {
		pet.setBirthDate(LocalDate.now());

		pet.setBirthDate(null);

		assertThat(pet.getBirthDate()).isNull();
	}

	@Test
	@DisplayName("setType stores the pet type")
	void setType() {
		PetType dog = new PetType();
		dog.setName("dog");

		pet.setType(dog);

		assertThat(pet.getType()).isSameAs(dog);
		assertThat(pet.getType().getName()).isEqualTo("dog");
	}

	@Test
	@DisplayName("addVisit adds visits to the collection")
	void addVisit() {
		Visit first = new Visit();
		first.setDate(LocalDate.of(2024, 1, 1));
		Visit second = new Visit();
		second.setDate(LocalDate.of(2024, 2, 1));

		pet.addVisit(first);
		pet.addVisit(second);

		assertThat(pet.getVisits()).containsExactly(first, second);
	}

	@Test
	@DisplayName("addVisit does not add the same visit twice")
	void addVisitDuplicate() {
		Visit visit = new Visit();

		pet.addVisit(visit);
		pet.addVisit(visit);

		assertThat(pet.getVisits()).hasSize(1);
	}

}
