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

import org.assertj.core.util.Lists;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.condition.DisabledInNativeImage;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.Pageable;
import org.springframework.http.MediaType;
import org.springframework.test.context.aot.DisabledInAotMode;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.ResultActions;
import org.springframework.test.web.servlet.request.MockMvcRequestBuilders;

import java.util.List;

import org.junit.jupiter.api.Nested;
import org.mockito.ArgumentCaptor;
import org.mockito.Mockito;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.ui.ExtendedModelMap;
import org.springframework.web.servlet.mvc.support.RedirectAttributesModelMap;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.BDDMockito.given;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

/**
 * Test class for the {@link VetController}
 */

@WebMvcTest(VetController.class)
@DisabledInNativeImage
@DisabledInAotMode
class VetControllerTests {

	@Autowired
	private MockMvc mockMvc;

	@MockitoBean
	private VetRepository vets;

	private Vet james() {
		Vet james = new Vet();
		james.setFirstName("James");
		james.setLastName("Carter");
		james.setId(1);
		return james;
	}

	private Vet helen() {
		Vet helen = new Vet();
		helen.setFirstName("Helen");
		helen.setLastName("Leary");
		helen.setId(2);
		Specialty radiology = new Specialty();
		radiology.setId(1);
		radiology.setName("radiology");
		helen.addSpecialty(radiology);
		return helen;
	}

	@BeforeEach
	void setup() {
		given(this.vets.findAll()).willReturn(Lists.newArrayList(james(), helen()));
		given(this.vets.findAll(any(Pageable.class)))
			.willReturn(new PageImpl<Vet>(Lists.newArrayList(james(), helen())));

	}

	@Test
	void showVetListHtml() throws Exception {

		mockMvc.perform(MockMvcRequestBuilders.get("/vets.html?page=1"))
			.andExpect(status().isOk())
			.andExpect(model().attributeExists("listVets"))
			.andExpect(view().name("vets/vetList"));

	}

	@Test
	void showVetListRedirectsOutOfBoundsPageToFirstPage() throws Exception {
		for (int page : List.of(0, 2)) {
			mockMvc.perform(get("/vets.html").param("page", Integer.toString(page)))
				.andExpect(status().is3xxRedirection())
				.andExpect(redirectedUrl("/vets.html?page=1"));
		}
	}

	@Test
	void showResourcesVetList() throws Exception {
		ResultActions actions = mockMvc.perform(get("/vets").accept(MediaType.APPLICATION_JSON))
			.andExpect(status().isOk());
		actions.andExpect(content().contentType(MediaType.APPLICATION_JSON))
			.andExpect(jsonPath("$.vetList[0].id").value(1));
	}

	@Nested
	class PlainUnitTests {

		private VetRepository repository;

		private VetController controller;

		@BeforeEach
		void init() {
			repository = Mockito.mock(VetRepository.class);
			controller = new VetController(repository);
		}

		@Test
		void showVetListReturnsViewWithPaginationModel() {
			List<Vet> list = List.of(james());
			Page<Vet> page = new PageImpl<>(list, PageRequest.of(0, 5), 1);
			given(repository.findAll(any(Pageable.class))).willReturn(page);
			ExtendedModelMap model = new ExtendedModelMap();
			RedirectAttributesModelMap redirect = new RedirectAttributesModelMap();

			String view = controller.showVetList(1, model, redirect);

			assertThat(view).isEqualTo("vets/vetList");
			assertThat(model.getAttribute("currentPage")).isEqualTo(1);
			assertThat(model.getAttribute("totalPages")).isEqualTo(1);
			assertThat(model.getAttribute("totalItems")).isEqualTo(1L);
			assertThat(model.getAttribute("listVets")).isEqualTo(list);
			assertThat(redirect.asMap()).isEmpty();
		}

		@Test
		void showVetListWithNoVetsStillShowsFirstPage() {
			Page<Vet> page = new PageImpl<>(List.of(), PageRequest.of(0, 5), 0);
			given(repository.findAll(any(Pageable.class))).willReturn(page);
			ExtendedModelMap model = new ExtendedModelMap();
			RedirectAttributesModelMap redirect = new RedirectAttributesModelMap();

			String view = controller.showVetList(1, model, redirect);

			assertThat(view).isEqualTo("vets/vetList");
			assertThat(model.getAttribute("totalPages")).isEqualTo(0);
			assertThat(model.getAttribute("totalItems")).isEqualTo(0L);
		}

		@Test
		void showVetListRedirectsWhenPageBelowOne() {
			Page<Vet> page = new PageImpl<>(List.of(james()), PageRequest.of(0, 5), 1);
			given(repository.findAll(any(Pageable.class))).willReturn(page);
			ExtendedModelMap model = new ExtendedModelMap();
			RedirectAttributesModelMap redirect = new RedirectAttributesModelMap();

			String view = controller.showVetList(0, model, redirect);

			assertThat(view).isEqualTo("redirect:/vets.html");
			assertThat(redirect.asMap()).containsEntry("page", "1");
			assertThat(model.asMap()).isEmpty();
			ArgumentCaptor<Pageable> captor = ArgumentCaptor.forClass(Pageable.class);
			Mockito.verify(repository).findAll(captor.capture());
			assertThat(captor.getValue().getPageNumber()).isEqualTo(0);
			assertThat(captor.getValue().getPageSize()).isEqualTo(5);
		}

		@Test
		void showVetListRedirectsWhenPageAboveTotal() {
			Page<Vet> page = new PageImpl<>(List.of(james()), PageRequest.of(0, 5), 1);
			given(repository.findAll(any(Pageable.class))).willReturn(page);
			ExtendedModelMap model = new ExtendedModelMap();
			RedirectAttributesModelMap redirect = new RedirectAttributesModelMap();

			String view = controller.showVetList(2, model, redirect);

			assertThat(view).isEqualTo("redirect:/vets.html");
			assertThat(redirect.asMap()).containsEntry("page", "1");
			ArgumentCaptor<Pageable> captor = ArgumentCaptor.forClass(Pageable.class);
			Mockito.verify(repository).findAll(captor.capture());
			assertThat(captor.getValue().getPageNumber()).isEqualTo(1);
		}

		@Test
		void showVetListRedirectsWhenPageNegative() {
			Page<Vet> page = new PageImpl<>(List.of(james()), PageRequest.of(0, 5), 1);
			given(repository.findAll(any(Pageable.class))).willReturn(page);
			RedirectAttributesModelMap redirect = new RedirectAttributesModelMap();

			String view = controller.showVetList(-3, new ExtendedModelMap(), redirect);

			assertThat(view).isEqualTo("redirect:/vets.html");
			assertThat(redirect.asMap()).containsEntry("page", "1");
		}

		@Test
		void showResourcesVetListWrapsAllVets() {
			given(repository.findAll()).willReturn(List.of(james(), helen()));

			Vets result = controller.showResourcesVetList();

			assertThat(result.getVetList()).hasSize(2);
			assertThat(result.getVetList().get(0).getLastName()).isEqualTo("Carter");
			assertThat(result.getVetList().get(1).getLastName()).isEqualTo("Leary");
		}

	}

}
