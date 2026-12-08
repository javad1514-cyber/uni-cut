package com.unicut.app;

import android.content.ContentValues;
import android.content.Context;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;
import android.database.sqlite.SQLiteOpenHelper;

/** Local offline database for stock sheets/remnants and saved cutting orders. */
public final class UniDb extends SQLiteOpenHelper {
    public UniDb(Context c) { super(c, "uni_local.db", null, 2); }
    @Override public void onCreate(SQLiteDatabase db) {
        db.execSQL("CREATE TABLE stock (_id INTEGER PRIMARY KEY AUTOINCREMENT, material TEXT NOT NULL, label TEXT NOT NULL, width INTEGER NOT NULL, height INTEGER NOT NULL, quantity INTEGER NOT NULL, unit_price REAL NOT NULL, is_remnant INTEGER NOT NULL DEFAULT 0, created_at INTEGER NOT NULL)");
        db.execSQL("CREATE TABLE orders (_id INTEGER PRIMARY KEY AUTOINCREMENT, title TEXT NOT NULL, material TEXT NOT NULL, sheet_w INTEGER NOT NULL, sheet_h INTEGER NOT NULL, sheet_count INTEGER NOT NULL, kerf INTEGER NOT NULL, margin INTEGER NOT NULL, parts_text TEXT NOT NULL, result_text TEXT NOT NULL, created_at INTEGER NOT NULL)");
        db.execSQL("CREATE INDEX idx_stock_material ON stock(material)");
        db.execSQL("CREATE INDEX idx_orders_created ON orders(created_at)");
    }
    @Override public void onUpgrade(SQLiteDatabase db, int oldVersion, int newVersion) {
        if (oldVersion < 2) {
            db.execSQL("ALTER TABLE orders ADD COLUMN estimated_cost REAL NOT NULL DEFAULT 0");
        }
    }
    public long addStock(String material,String label,int w,int h,int qty,double price,boolean remnant) {
        if(material==null||material.trim().isEmpty()||w<=0||h<=0||qty<=0||price<0) throw new IllegalArgumentException("اطلاعات انبار معتبر نیست");
        ContentValues v=new ContentValues();v.put("material",material);v.put("label",label==null?"":label);v.put("width",w);v.put("height",h);v.put("quantity",qty);v.put("unit_price",price);v.put("is_remnant",remnant?1:0);v.put("created_at",System.currentTimeMillis());
        return getWritableDatabase().insertOrThrow("stock",null,v);
    }
    public boolean changeStockQuantity(long id,int qty) {
        if(qty<0) throw new IllegalArgumentException("تعداد نمی‌تواند منفی باشد");
        ContentValues v=new ContentValues();v.put("quantity",qty);
        return getWritableDatabase().update("stock",v,"_id=?",new String[]{String.valueOf(id)})>0;
    }
    public int deleteStock(long id) { return getWritableDatabase().delete("stock","_id=?",new String[]{String.valueOf(id)}); }

    public boolean updateStock(long id,String material,String label,int w,int h,int qty,double price,boolean remnant) {
        if(material==null||material.trim().isEmpty()||w<=0||h<=0||qty<0||price<0) throw new IllegalArgumentException("اطلاعات انبار معتبر نیست");
        ContentValues v=new ContentValues();v.put("material",material);v.put("label",label==null?"":label);v.put("width",w);v.put("height",h);v.put("quantity",qty);v.put("unit_price",price);v.put("is_remnant",remnant?1:0);
        return getWritableDatabase().update("stock",v,"_id=?",new String[]{String.valueOf(id)})>0;
    }
    /** Atomically consumes stock and optionally registers one usable rectangular remnant. */
    public void consumeStock(long id,int usedQty,int remW,int remH) {
        if(usedQty<=0||remW<0||remH<0||(remW==0)!=(remH==0)) throw new IllegalArgumentException("مقادیر مصرف معتبر نیست");
        SQLiteDatabase d=getWritableDatabase();d.beginTransaction();
        try {
            Cursor c=d.rawQuery("SELECT material,width,height,quantity,unit_price FROM stock WHERE _id=?",new String[]{String.valueOf(id)});
            if(!c.moveToFirst()){c.close();throw new IllegalArgumentException("قلم انبار پیدا نشد");}
            String material=c.getString(0);int width=c.getInt(1),height=c.getInt(2),qty=c.getInt(3);double price=c.getDouble(4);c.close();
            if(usedQty>qty)throw new IllegalArgumentException("موجودی کافی نیست");
            ContentValues u=new ContentValues();u.put("quantity",qty-usedQty);d.update("stock",u,"_id=?",new String[]{String.valueOf(id)});
            if(remW>0&&remH>0){
                if(remW>width||remH>height)throw new IllegalArgumentException("ابعاد باقیمانده از ورق اصلی بزرگ‌تر است");
                ContentValues r=new ContentValues();r.put("material",material);r.put("label","باقیمانده از موجودی #"+id);r.put("width",remW);r.put("height",remH);r.put("quantity",1);r.put("unit_price",0);r.put("is_remnant",1);r.put("created_at",System.currentTimeMillis());d.insertOrThrow("stock",null,r);
            }
            d.setTransactionSuccessful();
        } finally { d.endTransaction(); }
    }
    public double estimateStockCost(long id,int usedQty) {
        Cursor c=getReadableDatabase().rawQuery("SELECT unit_price,quantity FROM stock WHERE _id=?",new String[]{String.valueOf(id)});
        try { if(!c.moveToFirst())throw new IllegalArgumentException("قلم انبار پیدا نشد"); if(usedQty<=0||usedQty>c.getInt(1))throw new IllegalArgumentException("تعداد مصرف نامعتبر است"); return c.getDouble(0)*usedQty; } finally { c.close(); }
    }
    public Cursor allStockForExport(){return getReadableDatabase().rawQuery("SELECT _id,material,label,width,height,quantity,unit_price,is_remnant FROM stock ORDER BY _id",null);}
    public Cursor allOrdersForExport(){return getReadableDatabase().rawQuery("SELECT _id,title,material,sheet_w,sheet_h,sheet_count,kerf,margin,parts_text,result_text,created_at FROM orders ORDER BY _id",null);}
    public Cursor stock() { return getReadableDatabase().rawQuery("SELECT _id,material,label,width,height,quantity,unit_price,is_remnant FROM stock ORDER BY material,is_remnant DESC,width*height",null); }
    public long saveOrder(String title,String material,int sw,int sh,int count,int kerf,int margin,String parts,String result) {
        ContentValues v=new ContentValues();v.put("title",title);v.put("material",material);v.put("sheet_w",sw);v.put("sheet_h",sh);v.put("sheet_count",count);v.put("kerf",kerf);v.put("margin",margin);v.put("parts_text",parts);v.put("result_text",result);v.put("created_at",System.currentTimeMillis());
        return getWritableDatabase().insertOrThrow("orders",null,v);
    }
    public Cursor orders() { return getReadableDatabase().rawQuery("SELECT _id,title,material,sheet_count,created_at FROM orders ORDER BY created_at DESC",null); }
    public Cursor order(long id) { return getReadableDatabase().rawQuery("SELECT title,material,sheet_w,sheet_h,sheet_count,kerf,margin,parts_text,result_text FROM orders WHERE _id=?",new String[]{String.valueOf(id)}); }
}
