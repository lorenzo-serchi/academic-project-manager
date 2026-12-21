/*
 * SPDX-FileCopyrightText: 2025-2026 Lorenzo Serchi <lorenzo.serchi@tutanota.com>
 * SPDX-License-Identifier: MIT
 */

package io.github.lorenzo_serchi.projectmanager.core.adapters.rest.faq;

import com.fasterxml.jackson.databind.JsonNode;
import io.quarkiverse.bucket4j.runtime.RateLimited;
import jakarta.annotation.Nonnull;
import jakarta.inject.Inject;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotNull;
import jakarta.ws.rs.BeanParam;
import jakarta.ws.rs.Consumes;
import jakarta.ws.rs.DELETE;
import jakarta.ws.rs.GET;
import jakarta.ws.rs.PATCH;
import jakarta.ws.rs.POST;
import jakarta.ws.rs.Path;
import jakarta.ws.rs.PathParam;
import jakarta.ws.rs.Produces;
import jakarta.ws.rs.core.MediaType;
import jakarta.ws.rs.core.Response;
import jakarta.ws.rs.core.UriBuilder;
import java.net.URI;
import io.github.lorenzo_serchi.projectmanager.common.adapters.rest.auth.UserIdentity;
import io.github.lorenzo_serchi.projectmanager.common.adapters.rest.dto.LabelAssignmentRequest;
import io.github.lorenzo_serchi.projectmanager.common.application.dto.out.CursoredPageDto;
import io.github.lorenzo_serchi.projectmanager.common.application.mappers.IdMapper;
import io.github.lorenzo_serchi.projectmanager.core.adapters.rest.faq.dto.in.command.FaqCreationRequest;
import io.github.lorenzo_serchi.projectmanager.core.adapters.rest.faq.dto.in.query.FaqFetchOptionsDto;
import io.github.lorenzo_serchi.projectmanager.core.adapters.rest.faq.dto.in.query.FaqFetchRequest;
import io.github.lorenzo_serchi.projectmanager.core.adapters.rest.faq.dto.in.query.FaqListRequest;
import io.github.lorenzo_serchi.projectmanager.core.adapters.rest.faq.dto.out.FaqResponse;
import io.github.lorenzo_serchi.projectmanager.core.application.dto.faq.in.command.FaqCreationCommand;
import io.github.lorenzo_serchi.projectmanager.core.application.dto.faq.in.command.FaqLabelAssignmentCommand;
import io.github.lorenzo_serchi.projectmanager.core.application.dto.faq.in.command.FaqUpdateCommand;
import io.github.lorenzo_serchi.projectmanager.core.application.dto.faq.in.query.FaqFetchOptionalField;
import io.github.lorenzo_serchi.projectmanager.core.application.dto.faq.in.query.FaqFetchOptions;
import io.github.lorenzo_serchi.projectmanager.core.application.dto.faq.in.query.FaqFetchQuery;
import io.github.lorenzo_serchi.projectmanager.core.application.dto.faq.in.query.FaqListQuery;
import io.github.lorenzo_serchi.projectmanager.core.application.dto.faq.out.FaqDto;
import io.github.lorenzo_serchi.projectmanager.core.application.dto.faq.out.FaqsCursoredPageDto;
import io.github.lorenzo_serchi.projectmanager.core.application.services.FaqService;
import io.github.lorenzo_serchi.projectmanager.core.domain.model.faq.FaqException;
import io.github.lorenzo_serchi.projectmanager.core.domain.model.faq.FaqIdExt;
import io.github.lorenzo_serchi.projectmanager.core.domain.model.user.UserIdExt;
import org.eclipse.microprofile.openapi.annotations.Operation;
import org.eclipse.microprofile.openapi.annotations.media.Content;
import org.eclipse.microprofile.openapi.annotations.media.Schema;
import org.eclipse.microprofile.openapi.annotations.parameters.Parameter;
import org.eclipse.microprofile.openapi.annotations.parameters.RequestBody;
import org.eclipse.microprofile.openapi.annotations.responses.APIResponse;
import org.eclipse.microprofile.openapi.annotations.tags.Tag;

@Path("faqs")
@Tag(name = "faqs")
// TODO [portability] [production] use a framework-independent solution
@RateLimited(bucket = "user_light")
@RateLimited(bucket = "total_light")
public class FaqResource {

  private final FaqAuthorizationService authzService;
  private final FaqRequestMapper requestMapper;
  private final FaqService faqService;
  private final FaqCapabilitiesFactory capabilitiesFactory;
  private final UserIdentity subject;
  private final IdMapper idMapper;

  @Inject
  FaqResource(
      @Nonnull FaqAuthorizationService authzService,
      @Nonnull FaqRequestMapper requestMapper,
      @Nonnull FaqService faqService,
      @Nonnull FaqCapabilitiesFactory capabilitiesFactory,
      @Nonnull UserIdentity subject,
      @Nonnull IdMapper idMapper) {
    this.authzService = authzService;
    this.requestMapper = requestMapper;
    this.faqService = faqService;
    this.capabilitiesFactory = capabilitiesFactory;
    this.subject = subject;
    this.idMapper = idMapper;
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
              schema = @Schema(implementation = FaqResponse.class)))
  public Response createFaq(
      @NotNull @Valid FaqCreationRequest creationRequest,
      @Valid @BeanParam FaqFetchOptionsDto fetchOptionsDto) {
    final FaqCreationCommand creationCmd = requestMapper.toCreationCommand(creationRequest);
    authzService.authorizeFaqCreation(creationCmd);
    final FaqFetchOptions fetchOptions =
        requestMapper.toFetchOptions(fetchOptionsDto, subject.getId());

    final FaqDto faq = faqService.createFaq(creationCmd, fetchOptions);
    final FaqResponse faqResponse = toResponse(faq, fetchOptions);

    final URI location =
        UriBuilder.fromResource(FaqResource.class)
            .path(FaqResource.class, "getFaq")
            .resolveTemplate("id", faq.id())
            .build();
    return Response.created(location).entity(faqResponse).build();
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
  public @NotNull CursoredPageDto<@Valid FaqDto> listFaqs(
      @Valid @BeanParam FaqListRequest request) {
    final FaqListQuery query = requestMapper.toListQuery(request);
    final FaqListQuery authorizedQuery = authzService.authorizeFaqListQuery(query);
    return faqService.listFaqs(authorizedQuery);
  }

  @GET
  @Path("{id}")
  @Produces(MediaType.APPLICATION_JSON)
  @Operation(operationId = "getFaq", summary = "Fetch a FAQ by id.")
  public @NotNull @Valid FaqResponse getFaq(@Valid @BeanParam FaqFetchRequest request) {
    final FaqFetchQuery query = requestMapper.toFetchQuery(request, subject.getId());
    final FaqFetchQuery authorizedQuery = authzService.authorizeFaqFetchQuery(query);
    final FaqDto faq = faqService.getFaq(authorizedQuery);
    return toResponse(faq, authorizedQuery.fetchOptions());
  }

  @PATCH
  @Path("{id}")
  @Consumes("application/merge-patch+json")
  @Produces(MediaType.APPLICATION_JSON)
  @Operation(operationId = "updateFaq", summary = "Update a FAQ by id.")
  @RequestBody(
      content =
          @Content(schema = @Schema(description = "Patch to apply to the FAQ.", required = true)))
  public @NotNull @Valid FaqResponse updateFaq(
      @Valid @BeanParam FaqFetchRequest request,
      @NotNull(message = "{common.patch.body.required}") JsonNode patch) {
    final FaqFetchQuery query = requestMapper.toFetchQuery(request, subject.getId());
    final FaqDto existingFaq = this.faqService.getFaq(query);
    final FaqUpdateCommand update = requestMapper.toUpdateCommand(existingFaq, patch);
    final UserIdExt subjectId = authzService.authorizeFaqUpdate(existingFaq);
    final FaqFetchOptions fetchOptions =
        requestMapper.toFetchOptions(request.fetchOptions(), subjectId);

    final FaqDto updatedFaq = faqService.updateFaq(update, fetchOptions);

    return toResponse(updatedFaq, fetchOptions);
  }

  @DELETE
  @Path("{id}")
  @Operation(operationId = "deleteFaq", summary = "Delete a FAQ by id.")
  public void deleteFaq(
      @PathParam("id") @Parameter(description = "Identifier of the FAQ.", required = true)
          String faqIdString) {
    final FaqIdExt faqId =
        idMapper.toDomainThrowingOnInvalid(faqIdString, FaqIdExt::of, FaqException::ofNotFound);
    authzService.authorizeFaqTombstoning(faqId);
    faqService.tombstoneFaq(faqId);
  }

  @POST
  @Path("{id}/labels")
  @Consumes(MediaType.APPLICATION_JSON)
  @Operation(operationId = "addLabelToFaq", summary = "Add a label to a FAQ.")
  public void addLabelToFaq(
      @PathParam("id") @Parameter(description = "Identifier of the FAQ.", required = true)
          String faqId,
      @NotNull @Valid LabelAssignmentRequest request) {
    final FaqLabelAssignmentCommand command =
        requestMapper.toLabelAssignmentCommand(faqId, request.labelId());
    authzService.authorizeFaqLabelAssignment(command);
    faqService.addLabelToFaq(command);
  }

  @DELETE
  @Path("{faqId}/labels/{labelId}")
  @Operation(operationId = "removeLabelFromFaq", summary = "Remove a label from a FAQ.")
  public void removeLabelFromFaq(
      @PathParam("faqId") @Parameter(description = "Identifier of the FAQ.", required = true)
          String faqId,
      @PathParam("labelId")
          @Parameter(
              description = "Identifier of the label to remove from the FAQ.",
              required = true)
          String labelId) {
    final FaqLabelAssignmentCommand command =
        requestMapper.toLabelAssignmentCommand(faqId, labelId);
    authzService.authorizeFaqLabelRemoval(command);
    faqService.removeLabelFromFaq(command);
  }

  private @Nonnull FaqResponse toResponse(
      @Nonnull FaqDto faq, @Nonnull FaqFetchOptions fetchOptions) {
    return new FaqResponse(
        faq,
        fetchOptions.fieldsToInclude().contains(FaqFetchOptionalField.CAPABILITIES)
            ? capabilitiesFactory.constructFaqCapabilities(faq)
            : null);
  }
}
