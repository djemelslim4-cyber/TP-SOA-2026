package service;

import jakarta.ws.rs.*;
import jakarta.ws.rs.core.Context;
import jakarta.ws.rs.core.MediaType;
import jakarta.ws.rs.core.Response;
import jakarta.ws.rs.core.UriInfo;
import metier.PocheMetier;
import model.Poche;

import java.net.URI;

/**
 * Ressource REST "poches" : CRUD complet.
 *
 *  GET    /api/poches                     liste (filtres ?groupe=O-&statut=disponible&type=plasma)
 *  GET    /api/poches/{id}                une poche                          200 / 404
 *  POST   /api/poches                     enregistrement d'une collecte      201 / 400
 *  PUT    /api/poches/{id}                modification (ex. statut reservee) 200 / 400 / 404
 *  DELETE /api/poches/{id}                suppression                        204 / 404
 *  GET    /api/poches/stock               stock disponible par groupe        200
 */
@Path("/poches")
@Produces(MediaType.APPLICATION_JSON)
@Consumes(MediaType.APPLICATION_JSON)
public class PocheRest {

    private final PocheMetier metier = new PocheMetier();

    @GET
    public Response lister(@QueryParam("groupe") String groupe,
                           @QueryParam("statut") String statut,
                           @QueryParam("type") String type) {
        try {
            return Response.ok(metier.lister(groupe, statut, type)).build();
        } catch (RuntimeException e) {
            return Erreurs.depuis(e);
        }
    }

    @GET
    @Path("/stock")
    public Response stock() {
        try {
            return Response.ok(metier.stock()).build();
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

    @POST
    public Response creer(Poche p, @Context UriInfo uriInfo) {
        try {
            Poche creee = metier.creer(p);
            URI location = uriInfo.getAbsolutePathBuilder().path(String.valueOf(creee.getId())).build();
            return Response.created(location).entity(creee).build();
        } catch (RuntimeException e) {
            return Erreurs.depuis(e);
        }
    }

    @PUT
    @Path("/{id}")
    public Response modifier(@PathParam("id") Long id, Poche p) {
        try {
            return Response.ok(metier.modifier(id, p)).build();
        } catch (RuntimeException e) {
            return Erreurs.depuis(e);
        }
    }

    @DELETE
    @Path("/{id}")
    public Response supprimer(@PathParam("id") Long id) {
        try {
            metier.supprimer(id);
            return Response.noContent().build();
        } catch (RuntimeException e) {
            return Erreurs.depuis(e);
        }
    }
}
