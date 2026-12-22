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

import java.util.List;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

/**
 * Unit tests for {@link Vets}.
 */
class VetsTest {

	private Vets vets;

	@BeforeEach
	void setup() {
		vets = new Vets();
	}

	@Test
	@DisplayName("getVetList lazily creates an empty list")
	void getVetListReturnsEmptyListInitially() {
		List<Vet> list = vets.getVetList();

		assertThat(list).isNotNull().isEmpty();
	}

	@Test
	@DisplayName("getVetList returns the same list instance on repeated calls")
	void getVetListReturnsSameInstance() {
		List<Vet> first = vets.getVetList();
		List<Vet> second = vets.getVetList();

		assertThat(second).isSameAs(first);
	}

	@Test
	@DisplayName("elements added to the list are retained")
	void getVetListRetainsAddedElements() {
		Vet vet = new Vet();
		vet.setFirstName("James");
		vet.setLastName("Carter");

		vets.getVetList().add(vet);

		assertThat(vets.getVetList()).hasSize(1).containsExactly(vet);
	}

}
