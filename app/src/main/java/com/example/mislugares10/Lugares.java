package com.example.mislugares10;

import android.content.Context;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;

import java.util.ArrayList;
import java.util.List;

public class Lugares {
    final static String TAG = "MisLugares";
    protected static GeoPunto posicionActual = new GeoPunto(0,0);
    protected static List< Lugar > vectorLugares = ejemploLugares();

    public Lugares(){
        vectorLugares = ejemploLugares();
    }

    public static Lugar elemento(int id){
        Lugar lugar = null;
        SQLiteDatabase db = LugaresDB.getReadableDatabase();
        Cursor cursor = db.rawQuery("SELECT * from lugares WHERE _id ="
                + id,null);
        if(cursor.moveToNext()){
            lugar = new Lugar();
            lugar.setNombre(cursor.getString(1));
            lugar.setDireccion(cursor.getString(2));
            lugar.setPosicion(new GeoPunto(cursor.getDouble(3),
                    cursor.getDouble(4)));
            lugar.setTipo(TipoLugar.values()[cursor.getInt(5)]);
            lugar.setFoto(cursor.getString(6));
            lugar.setTelefono(cursor.getInt(7));
            lugar.setUrl(cursor.getString(8));
            lugar.setComentario(cursor.getString(9));
            lugar.setFecha(cursor.getLong(10));
            lugar.setValoracion(cursor.getFloat(11));
        }
        cursor.close();
        db.close();
        return lugar;
    }

    public static void actualizarLugar(int id, Lugar lugar){
        SQLiteDatabase db = LugaresDB.getWritableDatabase();
        db.execSQL("UPDATE lugares set nombre = '" + lugar.getNombre()
                + "',direccion='" + lugar.getDireccion()
                + "',longitud=" + lugar.getPosicion().getLongitud()
                + ",latitud=" + lugar.getPosicion().getLatitud()
                + ",tipo=" + lugar.getTipo().ordinal()
                + ",foto='" + lugar.getFoto()
                + "',telefono=" + lugar .getTelefono()
                + ",url='" + lugar.getUrl()
                + "',comentario='" + lugar.getComentario()
                + "',fecha=" + lugar.getFecha()
                + ",valoracion=" + lugar.getValoracion()
                + " WHERE _id=" + id);
        db.close();
    }

    static void anyade(Lugar lugar){
        vectorLugares.add(lugar);
    }

    public static int nuevo(){
        int id = -1;
        Lugar lugar = new Lugar();
        SQLiteDatabase db = LugaresDB.getWritableDatabase();
        db.execSQL("INSERT INTO lugares (longitud,latitud,tipo,fecha) values ("
                + lugar.getPosicion().getLongitud() +","
                + lugar.getPosicion().getLatitud() + ","
                + lugar.getTipo().ordinal() + ","
                + lugar.getFecha() + ")");
        Cursor c = db.rawQuery("SELECT _id from lugares WHERE fecha ="
                + lugar.getFecha(), null );
        if (c.moveToNext())
            id = c.getInt(0);
        c.close();
        db.close();
        return id;
    }

    public static void borrar(int id){
        SQLiteDatabase db = LugaresDB.getWritableDatabase();
        db.execSQL("DELETE FROM lugares WHERE _id = " + id);
        db.close();
    }

    public static int size() {
        return vectorLugares.size();
    }

    public static ArrayList< Lugar > ejemploLugares(){
        ArrayList < Lugar > lugares = new ArrayList < Lugar >();
        lugares.add(new Lugar("Escuela Politécnica Superior de Gandía",
                "C/ Paranimf, 1 46730 Gandia (SPAIN)", -0.166093, 38.995656,
                TipoLugar.EDUCACION, 962849300, "http://www.epsg.upv.es",
                "Uno de los mejores lugares para formarse.", 3));
        lugares.add(new Lugar("El Chañar","Ruta Prov. 228",
                -64.5404009,-32.0672181,TipoLugar.RESTAURANTE,515273,
                "https://www.elchanar.com.ar","Un gran lugar para comer",3));
        lugares.add(new Lugar("Al de siempre",
                "P.Industrial Junto Molí Nou - 46722, Benifla (Valencia)",
                -0.190642, 38.925857, TipoLugar.BAR, 636472405,
                "", "No te pierdas el arroz en calabaza.", 3));
        lugares.add(new Lugar("Barranco del Infierno",
                "Vía Verde del rio Serpis. Villalonga (Valencia)",
                -0.295058, 38.867180, TipoLugar.NATURALEZA, 0,
                "http://eosegaos.blogspot.com.es/2009/02/1orcha-villalonga-via-verde-del-rio.html",
                "Espectacular ruta para bici o andar", 4));
        lugares.add(new Lugar("La Vital",
                "Avda. La Vital, 0 46701 Gandia (Valencia)", -0.1720092,
                38.9705949, TipoLugar.COMPRAS, 962881070,
                "http://www.lavital.es/", "El típico centro comercial", 2));
        lugares.add(new Lugar("androidcurso.com", "ciberespacio",
                0.0, 0.0, TipoLugar.EDUCACION,
                962849300, "http://androidcurso.com",
                "Amplía tus conocimientos sobre Android.", 5));
        return lugares;
    }

    private static LugaresDB LugaresDB;

    public static void inicializaDB(Context contexto){
        LugaresDB = new LugaresDB(contexto);
    }

    public static Cursor listado(){
        SQLiteDatabase db = LugaresDB.getReadableDatabase();
        return db.rawQuery("SELECT * FROM lugares",null);
    }

    public static int buscarNombre(String nombre){
        int id = -1;
        SQLiteDatabase db = LugaresDB.getReadableDatabase();
        Cursor c = db.rawQuery("SELECT * FROM lugares WHERE nombre = '"
                + nombre + "'",null);
        if(c.moveToNext()){
            id = c.getInt(0);
        }
        c.close();
        db.close();
        return id;
    }

    public static int primerId(){
        int id = -1;
        SQLiteDatabase db = LugaresDB.getReadableDatabase();

        Cursor c = db.rawQuery("SELECT _id FROM lugares ORDER BY _id asc LIMIT 1 ",
                null);
        if (c.moveToNext()) {
            id = c.getInt(0);
        }
        c.close();
        db.close();
        return id;
    }
}