package itson.restaurantsmongo;

import com.mongodb.client.*;
import com.mongodb.client.model.Filters;
import com.mongodb.client.model.Updates;
import com.mongodb.client.result.DeleteResult;
import com.mongodb.client.result.UpdateResult;
import java.util.Arrays;
import org.bson.Document;

/**
 *
 * @author Ricardo
 */
public class RestaurantsMongo {

     public static void main(String[] args) {
        
        MongoClient cliente = MongoClients.create("mongodb://localhost:27017");
        MongoDatabase db = cliente.getDatabase("restaurantesDB");
        MongoCollection<Document> col = db.getCollection("resturantes");

        Document document = new Document();
        document.append("Nombre", "Cafe de la Plaza");
        col.insertOne(document);
         
        col.insertMany(Arrays.asList(
            new Document("name", "Espresso Express")
                .append("stars", 4.8)
                .append("categories", Arrays.asList("Café", "Rápido", "Takeaway")),
            new Document("name", "The Tea House")
                .append("stars", 3.9)
                .append("categories", Arrays.asList("Té", "Infusiones", "Postres")),
            new Document("name", "Morning Brew")
                .append("stars", 4.0)
                .append("categories", Arrays.asList("Café", "Desayuno", "Bakery"))
        ));

        System.out.println("Restaurantes con 4.5 o mas");
        for (Document d : col.find(Filters.gte("stars", 4.5))) {
            System.out.println(d.toJson());
        }

        System.out.println("Restaurante con nombre que contiene la palabra Café");
        for (Document d : col.find(Filters.regex("name", "Café", "i"))) {
            System.out.println(d.toJson());
        }

        System.out.println("Categoria que incluye Postres");
        for (Document d : col.find(Filters.eq("categories", "Postres"))) {
            System.out.println(d.toJson());
        }

        System.out.println("Entre 3 y 4.3 estrellas");
        for (Document d : col.find(Filters.and(
                Filters.gte("stars", 3.0),
                Filters.lte("stars", 4.3)))) {
            System.out.println(d.toJson());
        }

        System.out.println("Nombre empieza con T");
        for (Document d : col.find(Filters.regex("name", "^T"))) {
            System.out.println(d.toJson());
        }

        UpdateResult r1 = col.updateOne(
                Filters.eq("name", "Morning Brew"),
                Updates.set("stars", 4.5));
        System.out.println("Modificado Morning Brew: " + r1.getModifiedCount());

        UpdateResult r2 = col.updateMany(
                Filters.in("categories", "Bakery", "Desayuno"),
                Updates.inc("stars", 0.2));
        System.out.println("Modificados Bakery/Desayuno: " + r2.getModifiedCount());

        UpdateResult r3 = col.updateOne(
                Filters.eq("name", "Café de la Plaza"),
                Updates.combine(
                        Updates.set("phone", "555-111-2222"),
                        Updates.set("open", true)));
        System.out.println("Modificado Café de la Plaza: " + r3.getModifiedCount());

        Document toDelete1 = col.find(Filters.eq("name", "Espresso Express")).first();
        System.out.println("Eliminado: " + (toDelete1 != null ? toDelete1.toJson() : "no encontrado"));
        col.deleteOne(Filters.eq("name", "Espresso Express"));

        System.out.println("Eliminados (stars < 4.0):");
        for (Document d : col.find(Filters.lt("stars", 4.0))) {
            System.out.println(d.toJson());
        }
        col.deleteMany(Filters.lt("stars", 4.0));

        System.out.println("Eliminados (Takeaway o Infusiones):");
        for (Document d : col.find(Filters.in("categories", "Takeaway", "Infusiones"))) {
            System.out.println(d.toJson());
        }
        col.deleteMany(Filters.in("categories", "Takeaway", "Infusiones"));

        System.out.println("Base de Datos final");
        for (Document d : col.find()) {
            System.out.println(d.toJson());
        }

        cliente.close();
    }
}
