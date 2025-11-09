package com.example.mislugares10;

import android.annotation.SuppressLint;
import android.app.Activity;
import android.app.AlertDialog;
import android.content.Context;
import android.content.DialogInterface;
import android.content.Intent;
import android.graphics.Bitmap;
import android.graphics.BitmapFactory;
import android.net.Uri;
import android.os.Bundle;
import android.os.Environment;
import android.provider.MediaStore;
import android.view.Menu;
import android.view.MenuItem;
import android.view.View;
import android.widget.ImageView;
import android.widget.RatingBar;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.Toolbar;
import androidx.core.content.FileProvider;

import java.io.File;
import java.io.FileNotFoundException;
import java.text.DateFormat;
import java.util.Date;

public class VistaLugar extends AppCompatActivity {
    private long id;
    private Lugar lugar;
    private ImageView imageview;
    final static int RESULTADO_EDITAR = 1;
    final static int RESULTADO_GALERIA = 1;
    final static int RESULTADO_FOTO = 1;
    private Uri uriFoto;

    @Override
    protected void onCreate(Bundle savedInstancestate){
        super.onCreate(savedInstancestate);
        setContentView(R.layout.vista_lugar);

        Toolbar toolbar = findViewById(R.id.toolbar);
        setSupportActionBar(toolbar);
        getSupportActionBar().setDisplayHomeAsUpEnabled(true);

        Bundle extras = getIntent().getExtras();
        id = extras.getLong("id", -1);
        imageview = (ImageView) findViewById(R.id.foto);
        actualizarVistas();
    }

    public void actualizarVistas(){
        lugar = Lugares.elemento((int) id);
        TextView nombre = findViewById(R.id.nombre);
        nombre.setText(lugar.getNombre());
        ImageView logo_tipo = findViewById(R.id.logo_tipo);
        logo_tipo.setImageResource(lugar.getTipo().getRecurso());
        TextView tipo = findViewById(R.id.tipo);
        tipo.setText(lugar.getTipo().getTexto());
        TextView direccion = findViewById(R.id.direccion);
        direccion.setText(lugar.getDireccion());
        TextView telefono = findViewById(R.id.telefono);
        telefono.setText(Integer.toString(lugar.getTelefono()));
        TextView url = findViewById(R.id.url);
        url.setText(lugar.getUrl());
        TextView comentario = findViewById(R.id.comentario);
        comentario.setText(lugar.getComentario());
        TextView fecha = findViewById(R.id.fecha);
        fecha.setText(DateFormat.getDateInstance().format(
                new Date(lugar.getFecha())));
        TextView hora = findViewById(R.id.hora);
        hora.setText(DateFormat.getTimeInstance().format(
                new Date(lugar.getFecha())));
        RatingBar valoracion = findViewById(R.id.valoracion);
        valoracion.setRating(lugar.getValoracion());
        valoracion.setOnRatingBarChangeListener(
                new RatingBar.OnRatingBarChangeListener() {
                    @Override
                    public void onRatingChanged(RatingBar ratingBar,
                                                float valor, boolean fromUser) {
                        lugar.setValoracion(valor);
                        Lugares.actualizarLugar((int) id, lugar);
                    }
                }
        );
        ponerFoto(imageview, lugar.getFoto());
    }

    public boolean onCreateOptionsMenu(Menu menu){
        getMenuInflater().inflate(R.menu.menu_vista_lugar, menu);
        return true;
    }

    public void lanzarBorrar(){
        new AlertDialog.Builder(this)
                .setTitle("Borrado de lugar")
                .setMessage("¿Estás seguro de querer eliminar este lugar?")
                .setPositiveButton("Ok", new DialogInterface.OnClickListener() {
                    @Override
                    public void onClick(DialogInterface dialog, int cualBoton) {
                        Lugares.borrar((int) id);
                        finish();
                    }
                })
                .setNegativeButton("Cancelar", null)
                .show();
    }

    public void lanzarEditarLugar(){
        Intent i = new Intent(VistaLugar.this, EdicionLugar.class);
        i.putExtra("id", id);
        startActivityForResult(i, 1234);
    }

    @SuppressLint("MissingSuperCall")
    public void onActivityResult(int requestCode, int resultCode,
                                 Intent data){
        if (requestCode==1234){
            actualizarVistas();
            findViewById(R.id.scrollView1).invalidate();
        } else if (requestCode == RESULTADO_FOTO
                && resultCode == Activity.RESULT_OK
                && lugar!=null && uriFoto!=null ){
            lugar.setFoto(uriFoto.toString());
            Lugares.actualizarLugar((int) id, lugar); // Nueva linea
            ponerFoto(imageview,lugar.getFoto());
        } else if(requestCode == RESULTADO_GALERIA
                && resultCode == Activity.RESULT_OK){
            lugar.setFoto(data.getDataString());
            Lugares.actualizarLugar((int) id, lugar); // Nueva linea
            ponerFoto(imageview, lugar.getFoto());
        }
    }

    @Override
    public boolean onOptionsItemSelected(MenuItem item) {
        int idItem = item.getItemId();

        if (idItem == R.id.accion_compartir) {
            Intent intent = new Intent(Intent.ACTION_SEND);
            intent.setType("text/plain");
            intent.putExtra(Intent.EXTRA_TEXT,
                    lugar.getNombre() + " - " + lugar.getUrl());
            startActivity(intent);
            return true;

        } else if (idItem == R.id.accion_llegar) {
            verMapa(null);
            return true;

        } else if (idItem == R.id.accion_borrar) {
            lanzarBorrar();
            return true;

        } else if (idItem == R.id.accion_editar) {
            lanzarEditarLugar();
            return true;

        } else {
            return super.onOptionsItemSelected(item);
        }
    }

    public void verMapa(View view){
        Uri uri;
        double lat = lugar.getPosicion().getLatitud();
        double lon = lugar.getPosicion().getLongitud();
        if (lat != 0 || lon != 0) {
            uri = Uri.parse("geo:" + lat + "," + lon);
        } else {
            uri = Uri.parse("geo:0,0?q=" + lugar.getDireccion());
        }
        Intent intent = new Intent(Intent.ACTION_VIEW, uri);
        startActivity(intent);
    }

    public void llamadaTelefono(View view){
        startActivity(new Intent(Intent.ACTION_DIAL,
                Uri.parse("tel:" + lugar.getTelefono())));
    }

    public void paginaWeb(View view){
        startActivity(new Intent(Intent.ACTION_VIEW,
                Uri.parse(lugar.getUrl())));
    }

    public void galeria(View view){
        Intent intent = new Intent(Intent.ACTION_GET_CONTENT);
        intent.addCategory(Intent.CATEGORY_OPENABLE);
        intent.setType("image/*");
        startActivityForResult(intent, RESULTADO_GALERIA);
    }

    protected void ponerFoto(ImageView imageview, String uri){
        if (uri != null) {
            imageview.setImageBitmap(reduceBitmap(this,uri,1024,1024));
        } else {
            imageview.setImageBitmap(null);
        }
    }

    public void tomarFoto(View view) {
        Intent intent = new Intent(MediaStore.ACTION_IMAGE_CAPTURE);

        File fotoArchivo = new File(getExternalFilesDir(null),
                "img_" + (System.currentTimeMillis() / 1000) + ".jpg");
        uriFoto = FileProvider.getUriForFile(this, getPackageName() + ".provider", fotoArchivo);

        intent.putExtra(MediaStore.EXTRA_OUTPUT, uriFoto);
        intent.addFlags(Intent.FLAG_GRANT_WRITE_URI_PERMISSION | Intent.FLAG_GRANT_READ_URI_PERMISSION);

        startActivityForResult(intent, RESULTADO_FOTO);
    }

    public void eliminarFoto(View view){
        new AlertDialog.Builder(this)
                .setTitle("Eliminacion de foto")
                .setMessage("Estas seguro?")
                .setPositiveButton("Aceptar", new DialogInterface.OnClickListener(){
                    @Override
                    public void onClick(DialogInterface dialog, int cualBoton) {
                        lugar.setFoto(null);
                        Lugares.actualizarLugar((int) id, lugar);
                        ponerFoto(imageview,null);
                    }
                })
                .setNegativeButton("Cancelar",null)
                .show();
    }

    public static Bitmap reduceBitmap(Context contexto, String uri,
                                      int MaxAncho, int MaxAlto){
        try{
            final BitmapFactory.Options options = new BitmapFactory.Options();
            options.inJustDecodeBounds = true;
            BitmapFactory.decodeStream(contexto.getContentResolver()
                    .openInputStream(Uri.parse(uri)),null,options);
            options.inSampleSize = (int) Math.max(
                    Math.ceil(options.outWidth / MaxAncho),
                    Math.ceil(options.outHeight / MaxAlto));
            options.inJustDecodeBounds = false;
            return BitmapFactory.decodeStream(contexto.getContentResolver()
                    .openInputStream(Uri.parse(uri)),null,options);
        }
        catch (FileNotFoundException e){
            Toast.makeText(contexto,"File Not Found",
                    Toast.LENGTH_LONG).show();
            e.printStackTrace();
            return null;
        }
    }
}