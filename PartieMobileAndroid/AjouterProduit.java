package com.example.elayech.produits;

import androidx.appcompat.app.AppCompatActivity;

import android.os.AsyncTask;
import android.os.Bundle;
import android.view.View;
import android.widget.ArrayAdapter;
import android.widget.EditText;
import android.widget.ListView;
import android.widget.TextView;

import org.json.JSONArray;
import org.json.JSONException;
import org.json.JSONObject;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.io.OutputStream;
import java.net.HttpURLConnection;
import java.net.URL;
import java.net.URLEncoder;
import java.util.concurrent.ExecutionException;

public class AjouterProduit extends AppCompatActivity {
    EditText Name,Description,Price;
    String theName,theDescription; double thePrice;
    TextView Etat;

    public String flux="";
    private class ProductAddTask extends AsyncTask<Void, Void, String> {
        @Override
        protected String doInBackground(Void... voids) {

            String url = "http://192.168.30.22/androidphp/create_product.php";
            String nomProduit = theName;
            String descriptionProduit = theDescription;
            double prixProduit = thePrice;
            String serverResponse = "";
            try {
                URL urlObj = new URL(url);
                HttpURLConnection conn = (HttpURLConnection) urlObj.openConnection();

                // Configuration de la connexion
                conn.setDoOutput(true);
                conn.setRequestMethod("POST");

                // Paramètres à envoyer
                String parametres = "name=" + URLEncoder.encode(nomProduit, "UTF-8") +
                        "&description=" + URLEncoder.encode(descriptionProduit, "UTF-8") +
                        "&price=" + prixProduit;

                // Envoi des données
                OutputStream outputStream = conn.getOutputStream();
                outputStream.write(parametres.getBytes());
                outputStream.flush();
                outputStream.close();

                // Lecture de la réponse
                InputStream inputStream = conn.getInputStream();
                BufferedReader bufferedReader = new BufferedReader(new InputStreamReader(inputStream));
                StringBuilder response = new StringBuilder();
                String line;

                while ((line = bufferedReader.readLine()) != null) {
                    response.append(line);
                }

                bufferedReader.close();
                inputStream.close();

                // Réponse du serveur
                serverResponse = response.toString();
                // Faire quelque chose avec la réponse si nécessaire
                // Etat.setText(serverResponse);


                conn.disconnect();
            } catch (IOException e) {
                e.printStackTrace();
                serverResponse = "erreur";
                serverResponse = "Erreur: " + e.getMessage(); // Afficher le message d'erreur réel
                //Etat.setText(serverResponse);
                // Gérer les erreurs ici
                //  Etat.setText("" + "erreur");
            }

            return serverResponse;
        }
        protected void onPostExecute(String result) {
            super.onPostExecute(result);

        }
    }


    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_ajouter_produit);
        Name=(EditText) findViewById(R.id.Name);
        Description=(EditText) findViewById(R.id.Description);
        Price=(EditText) findViewById(R.id.Price);
        Etat=(TextView) findViewById(R.id.Resultat_Ajout);


    }
    public void Ajouter_Produit(View V)
    {
      theName=Name.getText().toString(); theDescription=Description.getText().toString();
      thePrice=Double.parseDouble(Price.getText().toString());
      ProductAddTask tache=new ProductAddTask();
        tache.execute();

        try{ flux=tache.get(); //Récupération de la réponse de la page web php déclenchée (url)
            //Etat.setText(flux);

            // Analyse de la réponse JSON

            JSONObject jsonResponse = new JSONObject(flux);

            int succes=Integer.parseInt(jsonResponse.getString("success"));
            if(succes==1)
                Etat.setText(getResources().getString(R.string.label_succes));
            else
                Etat.setText(getResources().getString(R.string.label_erreur));




        } catch (JSONException e) {
            e.printStackTrace();
            //Etat.setText(e.getMessage());
            // Gérer les erreurs d'analyse JSON ici
        }
        catch (ExecutionException | InterruptedException e) {
            e.printStackTrace();
        }


    }
}