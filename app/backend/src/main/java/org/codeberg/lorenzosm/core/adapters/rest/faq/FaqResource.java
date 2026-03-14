/*
 * SPDX-FileCopyrightText: 2025-2026 Lorenzo Serchi <lorenzo.serchi@tutanota.com>
 * SPDX-License-Identifier: MIT
 */

package org.codeberg.lorenzosm.core.adapters.rest.faq;

import io.quarkiverse.bucket4j.runtime.RateLimited;
import jakarta.annotation.Nonnull;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
import jakarta.ws.rs.BeanParam;
import jakarta.ws.rs.Consumes;
import jakarta.ws.rs.GET;
import jakarta.ws.rs.POST;
import jakarta.ws.rs.Path;
import jakarta.ws.rs.PathParam;
import jakarta.ws.rs.Produces;
import jakarta.ws.rs.core.MediaType;
import jakarta.ws.rs.core.Response;
import jakarta.ws.rs.core.UriBuilder;
import java.net.URI;
import java.util.Set;
import org.codeberg.lorenzosm.common.application.dto.in.Query;
import org.codeberg.lorenzosm.common.application.dto.out.CursoredPageDto;
import org.codeberg.lorenzosm.core.adapters.rest.faq.dto.AddLabelToFaqRequest;
import org.codeberg.lorenzosm.core.adapters.rest.faq.dto.CreateFaqRequest;
import org.codeberg.lorenzosm.core.adapters.rest.faq.dto.GetFaqRequest;
import org.codeberg.lorenzosm.core.adapters.rest.faq.dto.ListFaqsRequest;
import org.codeberg.lorenzosm.core.application.dto.faq.in.AddLabelToFaqCommand;
import org.codeberg.lorenzosm.core.application.dto.faq.in.CreateFaqCommand;
import org.codeberg.lorenzosm.core.application.dto.faq.in.FaqCursor;
import org.codeberg.lorenzosm.core.application.dto.faq.in.GetFaqQuery;
import org.codeberg.lorenzosm.core.application.dto.faq.out.FaqDto;
import org.codeberg.lorenzosm.core.application.dto.faq.out.FaqSummaryDto;
import org.codeberg.lorenzosm.core.application.dto.label.out.LabelSummaryDto;
import org.codeberg.lorenzosm.core.application.services.faq.FaqService;
import org.codeberg.lorenzosm.core.domain.model.faq.Faq;
import org.eclipse.microprofile.openapi.annotations.Operation;
import org.eclipse.microprofile.openapi.annotations.media.Content;
import org.eclipse.microprofile.openapi.annotations.media.Schema;
import org.eclipse.microprofile.openapi.annotations.parameters.Parameter;
import org.eclipse.microprofile.openapi.annotations.responses.APIResponse;
import org.eclipse.microprofile.openapi.annotations.tags.Tag;

@Path("/faqs")
@Tag(name = "faqs")
// FIXME: [portability] use a framework-independent solution
@RateLimited(bucket = "group1")
public class FaqResource {

  private final FaqAuthorizationService authorizationService;
  private final FaqRequestMapper requestMapper;
  private final FaqService faqService;

  FaqResource(
      @Nonnull FaqAuthorizationService authorizationService,
      @Nonnull FaqRequestMapper requestMapper,
      @Nonnull FaqService faqService) {
    this.authorizationService = authorizationService;
    this.requestMapper = requestMapper;
    this.faqService = faqService;
  }

  @POST
  @Consumes(MediaType.APPLICATION_JSON)
  @Produces(MediaType.APPLICATION_JSON)
  @Operation(operationId = "createFaq", summary = "Create a FAQ in a space.")
  @APIResponse(
      responseCode = "201",
      description = "The created FAQ.",
      content =
          @Content(
              mediaType = MediaType.APPLICATION_JSON,
              schema = @Schema(implementation = FaqDto.class)))
  public Response createFaq(@Valid CreateFaqRequest creationRequest) {
    final CreateFaqCommand createCommand = requestMapper.toCommand(creationRequest);

    authorizationService.authorizeCreate(createCommand);

    final FaqDto faq = faqService.createFaq(createCommand);

    final URI location =
        UriBuilder.fromResource(FaqResource.class)
            .path(FaqResource.class, "getFaq")
            .resolveTemplate("id", faq.getId())
            .build();

    return Response.created(location).entity(faq).build();
  }

  @GET
  @Path("{id}")
  @Produces(MediaType.APPLICATION_JSON)
  @Operation(operationId = "getFaq", summary = "Retrieve a FAQ by id.")
  public FaqDto getFaq(@Valid @BeanParam GetFaqRequest request) {
    final GetFaqQuery query = requestMapper.toQuery(request);

    final GetFaqQuery authorizedQuery = authorizationService.authorizeGet(query);

    return faqService.getFaq(authorizedQuery);
  }

  @GET
  @Produces(MediaType.APPLICATION_JSON)
  @Operation(operationId = "listFaqs", summary = "List FAQs matching specified filters.")
  @APIResponse(
      responseCode = "200",
      description = "The requested page of FAQs.",
      content =
          @Content(
              mediaType = MediaType.APPLICATION_JSON,
              schema = @Schema(implementation = FaqsCursoredPageDto.class)))
  public CursoredPageDto<FaqSummaryDto> listFaqs(@Valid @BeanParam ListFaqsRequest request) {
    final Query<Faq, FaqCursor> query = requestMapper.toQuery(request);

    final Query<Faq, FaqCursor> authorizedQuery = authorizationService.authorizeList(query);

    return faqService.listFaqs(authorizedQuery);
  }

  @POST
  @Path("{id}/labels")
  @Consumes(MediaType.APPLICATION_JSON)
  @Produces(MediaType.APPLICATION_JSON)
  @Operation(operationId = "addLabelToFaq", summary = "Add a label to a FAQ.")
  public Set<LabelSummaryDto> addLabelToTask(
      @PathParam("id")
      @Parameter(description = "Identifier of the FAQ.", required = true)
      @NotBlank(message = "{faq.add_label.faq_id.blank}")
      String faqId,

      @Valid AddLabelToFaqRequest request) {
    final AddLabelToFaqCommand command = requestMapper.toCommand(request, faqId);

    authorizationService.authorizeAssignFaqLabel(command);

    return faqService.addLabelToFaq(command);
  }

  @Schema(
      name = "FaqsPage",
      description =
          "A cursored page of FAQs. More FAQs may be fetched via cursor-based pagination.")
  abstract static class FaqsCursoredPageDto extends CursoredPageDto<FaqSummaryDto> {}
}
