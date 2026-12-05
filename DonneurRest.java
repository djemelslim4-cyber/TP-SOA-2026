package service;

import jakarta.ws.rs.*;
import jakarta.ws.rs.core.Context;
import jakarta.ws.rs.core.MediaType;
import jakarta.ws.rs.core.Response;
import jakarta.ws.rs.core.UriInfo;
import metier.DonneurMetier;
import model.Donneur;

import java.net.URI;

/**
 * Ressource REST "donneurs" : CRUD complet.
 *
 *  GET    /api/donneurs              liste (filtre optionnel ?groupe=O-)    200
 *  GET    /api/donneurs/{id}         un donneur                             200 / 404
 *  GET    /api/donneurs/{id}/poches  sous-ressource : poches du donneur     200 / 404
 *  POST   /api/donneurs              création                               201 / 400 / 409
 *  PUT    /api/donneurs/{id}         modification                           200 / 400 / 404 / 409
 *  DELETE /api/donneurs/{id}         suppression                            204 / 404 / 409
 */
@Path("/donneurs")
@Produces(MediaType.APPLICATION_JSON)
@Consumes(MediaType.APPLICATION_JSON)
public class DonneurRest {

    private final DonneurMetier metier = new DonneurMetier();

    @GET
    public Response lister(@QueryParam("groupe") String groupe) {
        try {
            return Response.ok(metier.lister(groupe)).build();
        } catch (RuntimeException e) {
            return Erreurs.depuis(e);
        }
    }

    @GET
    @Path("/{id}")
    public Response trouver(@PathParam("id") Long id) {
        try {
            return Response.ok(metier.trouver(id)).build();
        } catch (RuntimeException e) {
            return Erreurs.depuis(e);
        }
    }

    @GET
    @Path("/{id}/poches")
    public Response poches(@PathParam("id") Long id) {
        try {
            return Response.ok(metier.pochesDuDonneur(id)).build();
        } catch (RuntimeException e) {
            return Erreurs.depuis(e);
        }
    }

    @POST
    public Response creer(Donneur d, @Context UriInfo uriInfo) {
        try {
            Donneur cree = metier.creer(d);
            URI location = uriInfo.getAbsolutePathBuilder().path(String.valueOf(cree.getId())).build();
            return Response.created(location).entity(cree).build();          // 201 + en-tête Location
        } catch (RuntimeException e) {
            return Erreurs.depuis(e);
        }
    }

    @PUT
    @Path("/{id}")
    public Response modifier(@PathParam("id") Long id, Donneur d) {
        try {
            return Response.ok(metier.modifier(id, d)).build();
        } catch (RuntimeException e) {
            return Erreurs.depuis(e);
        }
    }

    @DELETE
    @Path("/{id}")
    public Response supprimer(@PathParam("id") Long id) {
        try {
            metier.supprimer(id);
            return Response.noContent().build();                              // 204
        } catch (RuntimeException e) {
            return Erreurs.depuis(e);
        }
    }
}
