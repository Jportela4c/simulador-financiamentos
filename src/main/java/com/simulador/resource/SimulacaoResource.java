package com.simulador.resource;

import com.simulador.dto.ErrorResponseDTO;
import com.simulador.dto.SimulacaoRequestDTO;
import com.simulador.dto.SimulacaoResponseDTO;
import com.simulador.mapper.SimulacaoMapper;
import com.simulador.service.SimulacaoService;
import jakarta.inject.Singleton;
import jakarta.validation.Valid;
import jakarta.ws.rs.Consumes;
import jakarta.ws.rs.GET;
import jakarta.ws.rs.POST;
import jakarta.ws.rs.Path;
import jakarta.ws.rs.PathParam;
import jakarta.ws.rs.Produces;
import jakarta.ws.rs.core.Context;
import jakarta.ws.rs.core.MediaType;
import jakarta.ws.rs.core.Response;
import jakarta.ws.rs.core.UriInfo;
import org.eclipse.microprofile.openapi.annotations.Operation;
import org.eclipse.microprofile.openapi.annotations.media.Content;
import org.eclipse.microprofile.openapi.annotations.media.Schema;
import org.eclipse.microprofile.openapi.annotations.responses.APIResponse;
import org.eclipse.microprofile.openapi.annotations.tags.Tag;

import java.net.URI;

@Path("/simulacoes")
@Produces(MediaType.APPLICATION_JSON)
@Tag(name = "Simulacoes", description = "Operacoes de simulacao de financiamentos")
@Singleton
public class SimulacaoResource {

    private final SimulacaoService simulacaoService;

    public SimulacaoResource(SimulacaoService simulacaoService) {
        this.simulacaoService = simulacaoService;
    }

    @POST
    @Consumes(MediaType.APPLICATION_JSON)
    @Operation(summary = "Cria uma simulacao de financiamento")
    @APIResponse(responseCode = "201", description = "Simulacao criada com sucesso",
            content = @Content(mediaType = MediaType.APPLICATION_JSON,
                    schema = @Schema(implementation = SimulacaoResponseDTO.class)))
    @APIResponse(responseCode = "400", description = "Payload invalido",
            content = @Content(mediaType = MediaType.APPLICATION_JSON,
                    schema = @Schema(implementation = ErrorResponseDTO.class)))
    public Response criar(@Valid SimulacaoRequestDTO requestDTO, @Context UriInfo uriInfo) {
        SimulacaoResponseDTO responseDTO = SimulacaoMapper.toResponse(simulacaoService.criarSimulacao(requestDTO));
        URI location = uriInfo.getAbsolutePathBuilder().path(String.valueOf(responseDTO.getId())).build();
        return Response.created(location).entity(responseDTO).build();
    }

    @GET
    @Path("/{id}")
    @Operation(summary = "Consulta uma simulacao por id")
    @APIResponse(responseCode = "200", description = "Simulacao encontrada",
            content = @Content(mediaType = MediaType.APPLICATION_JSON,
                    schema = @Schema(implementation = SimulacaoResponseDTO.class)))
    @APIResponse(responseCode = "404", description = "Simulacao nao encontrada",
            content = @Content(mediaType = MediaType.APPLICATION_JSON,
                    schema = @Schema(implementation = ErrorResponseDTO.class)))
    public Response buscarPorId(@PathParam("id") Long id) {
        return simulacaoService.findById(id)
                .map(SimulacaoMapper::toResponse)
                .map(Response::ok)
                .map(Response.ResponseBuilder::build)
                .orElseGet(() -> Response.status(Response.Status.NOT_FOUND)
                        .entity(new ErrorResponseDTO(404, "Simulacao nao encontrada"))
                        .build());
    }
}

