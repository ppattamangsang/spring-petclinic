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

import org.junit.jupiter.api.Test;
import org.springframework.util.SerializationUtils;

import static org.assertj.core.api.Assertions.assertThat;

/**
 * @author Dave Syer
 */
class VetTests {

	private Specialty specialty(int id, String name) {
		Specialty specialty = new Specialty();
		specialty.setId(id);
		specialty.setName(name);
		return specialty;
	}

	@Test
	void serialization() {
		Vet vet = new Vet();
		vet.setFirstName("Zaphod");
		vet.setLastName("Beeblebrox");
		vet.setId(123);
		@SuppressWarnings("deprecation")
		Vet other = (Vet) SerializationUtils.deserialize(SerializationUtils.serialize(vet));
		assertThat(other.getFirstName()).isEqualTo(vet.getFirstName());
		assertThat(other.getLastName()).isEqualTo(vet.getLastName());
		assertThat(other.getId()).isEqualTo(vet.getId());
	}

	@Test
	void newVetHasNoSpecialties() {
		Vet vet = new Vet();

		assertThat(vet.getSpecialties()).isEmpty();
		assertThat(vet.getNrOfSpecialties()).isZero();
	}

	@Test
	void getSpecialtiesInternalInitializesEmptySetOnce() {
		Vet vet = new Vet();

		assertThat(vet.getSpecialtiesInternal()).isEmpty();
		assertThat(vet.getSpecialtiesInternal()).isSameAs(vet.getSpecialtiesInternal());
	}

	@Test
	void addSpecialtyIncreasesCount() {
		Vet vet = new Vet();

		vet.addSpecialty(specialty(1, "radiology"));

		assertThat(vet.getNrOfSpecialties()).isEqualTo(1);
		assertThat(vet.getSpecialties()).extracting(Specialty::getName).containsExactly("radiology");
	}

	@Test
	void addSpecialtyIgnoresSameInstanceAddedTwice() {
		Vet vet = new Vet();
		Specialty radiology = specialty(1, "radiology");

		vet.addSpecialty(radiology);
		vet.addSpecialty(radiology);

		assertThat(vet.getNrOfSpecialties()).isEqualTo(1);
	}

	@Test
	void getSpecialtiesReturnsListSortedByName() {
		Vet vet = new Vet();
		vet.addSpecialty(specialty(3, "surgery"));
		vet.addSpecialty(specialty(1, "dentistry"));
		vet.addSpecialty(specialty(2, "radiology"));

		assertThat(vet.getSpecialties()).extracting(Specialty::getName)
			.containsExactly("dentistry", "radiology", "surgery");
		assertThat(vet.getNrOfSpecialties()).isEqualTo(3);
	}

}
