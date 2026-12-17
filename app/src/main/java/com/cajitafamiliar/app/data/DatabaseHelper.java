package com.cajitafamiliar.app.data;

import android.content.ContentValues;
import android.content.Context;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;
import android.database.sqlite.SQLiteOpenHelper;
import android.text.TextUtils;

import com.cajitafamiliar.app.model.Category;
import com.cajitafamiliar.app.model.Expense;
import com.cajitafamiliar.app.model.Supplier;
import com.cajitafamiliar.app.model.User;
import com.cajitafamiliar.app.util.ValidationUtils;

import java.util.ArrayList;
import java.util.List;

public class DatabaseHelper extends SQLiteOpenHelper {

    private static final String DATABASE_NAME = "cajita_familiar.db";
    private static final int DATABASE_VERSION = 1;

    // Tables
    public static final String TABLE_USERS = "usuarios";
    public static final String TABLE_CATEGORIES = "categorias";
    public static final String TABLE_SUPPLIERS = "proveedores";
    public static final String TABLE_EXPENSES = "gastos";

    public DatabaseHelper(Context context) {
        super(context.getApplicationContext(), DATABASE_NAME, null, DATABASE_VERSION);
    }

    @Override
    public void onConfigure(SQLiteDatabase db) {
        super.onConfigure(db);
        db.setForeignKeyConstraintsEnabled(true);
    }

    @Override
    public void onCreate(SQLiteDatabase db) {
        db.execSQL("CREATE TABLE " + TABLE_USERS + " (" +
                "id INTEGER PRIMARY KEY AUTOINCREMENT, " +
                "nombre TEXT NOT NULL, " +
                "correo TEXT NOT NULL UNIQUE, " +
                "contrasena TEXT NOT NULL, " +
                "emprendimiento TEXT NOT NULL, " +
                "fecha_creacion TEXT NOT NULL" +
                ")");

        db.execSQL("CREATE TABLE " + TABLE_CATEGORIES + " (" +
                "id INTEGER PRIMARY KEY AUTOINCREMENT, " +
                "nombre TEXT NOT NULL, " +
                "descripcion TEXT, " +
                "presupuesto REAL NOT NULL DEFAULT 0, " +
                "color_hex TEXT NOT NULL DEFAULT '#0F766E'" +
                ")");

        db.execSQL("CREATE TABLE " + TABLE_SUPPLIERS + " (" +
                "id INTEGER PRIMARY KEY AUTOINCREMENT, " +
                "nombre TEXT NOT NULL, " +
                "telefono TEXT NOT NULL, " +
                "correo TEXT, " +
                "rubro TEXT NOT NULL, " +
                "direccion TEXT, " +
                "notas TEXT" +
                ")");

        db.execSQL("CREATE TABLE " + TABLE_EXPENSES + " (" +
                "id INTEGER PRIMARY KEY AUTOINCREMENT, " +
                "concepto TEXT NOT NULL, " +
                "monto REAL NOT NULL, " +
                "fecha TEXT NOT NULL, " +
                "categoria_id INTEGER, " +
                "proveedor_id INTEGER, " +
                "metodo_pago TEXT NOT NULL, " +
                "estado TEXT NOT NULL, " +
                "notas TEXT, " +
                "usuario_registro TEXT, " +
                "FOREIGN KEY(categoria_id) REFERENCES " + TABLE_CATEGORIES + "(id) ON DELETE SET NULL, " +
                "FOREIGN KEY(proveedor_id) REFERENCES " + TABLE_SUPPLIERS + "(id) ON DELETE SET NULL" +
                ")");

        seedInitialData(db);
    }

    @Override
    public void onUpgrade(SQLiteDatabase db, int oldVersion, int newVersion) {
        db.execSQL("DROP TABLE IF EXISTS " + TABLE_EXPENSES);
        db.execSQL("DROP TABLE IF EXISTS " + TABLE_SUPPLIERS);
        db.execSQL("DROP TABLE IF EXISTS " + TABLE_CATEGORIES);
        db.execSQL("DROP TABLE IF EXISTS " + TABLE_USERS);
        onCreate(db);
    }

    private void seedInitialData(SQLiteDatabase db) {
        String today = ValidationUtils.getTodayIsoDate();

        // Demo user
        ContentValues userValues = new ContentValues();
        userValues.put("nombre", "Familia Mendoza");
        userValues.put("correo", "familia@cajitafamiliar.com");
        userValues.put("contrasena", "123456");
        userValues.put("emprendimiento", "Delicias & Artesanías La Familia");
        userValues.put("fecha_creacion", today);
        db.insert(TABLE_USERS, null, userValues);

        // Initial Categories
        long catInsumos = insertSeedCategory(db, "Insumos y Materia Prima", "Harinas, ingredientes, materiales base de producción", 450.00, "#0F766E");
        long catEmpaques = insertSeedCategory(db, "Empaques y Etiquetas", "Cajas, bolsas, stickers y presentación del producto", 150.00, "#F59E0B");
        long catServicios = insertSeedCategory(db, "Servicios Básicos", "Electricidad, agua, gas e internet del taller", 180.00, "#4F46E5");
        long catTransporte = insertSeedCategory(db, "Transporte y Envíos", "Combustible, fletes y mensajería a clientes", 120.00, "#059669");
        long catMantenimiento = insertSeedCategory(db, "Mantenimiento y Equipo", "Reparaciones, utensilios y limpieza del local", 100.00, "#E11D48");

        // Initial Suppliers
        long supSol = insertSeedSupplier(db, "Distribuidora El Sol", "987654321", "ventas@elsol.com", "Insumos", "Av. Comercio 245", "Entrega los martes y viernes");
        long supEmpaques = insertSeedSupplier(db, "Empaques del Valle", "954321876", "pedidos@empaquesvalle.com", "Empaques", "Jr. Los Pinos 118", "Descuento por compras mayores a 100 unidades");
        long supServicios = insertSeedSupplier(db, "Energía y Gas Central", "912345678", "atencion@energiacentral.com", "Servicios", "Zona Industrial Mz. B", "Vence los 15 de cada mes");
        long supEnvios = insertSeedSupplier(db, "Express Urbano", "965874123", "envios@expressurbano.com", "Transporte", "Calle Central 89", "Reparto el mismo día");

        // Initial Expenses
        insertSeedExpense(db, "Compra semanal de harina y azúcar", 145.50, today, catInsumos, supSol, "Efectivo", "Pagado", "Factura #00421", "Familia Mendoza");
        insertSeedExpense(db, "Cajas personalizadas x200 uds", 88.00, today, catEmpaques, supEmpaques, "Transferencia", "Pagado", "Pedido mensual", "Familia Mendoza");
        insertSeedExpense(db, "Recibo de energía del taller", 74.20, today, catServicios, supServicios, "Transferencia", "Pendiente", "Por vencer esta semana", "Familia Mendoza");
        insertSeedExpense(db, "Despacho de pedidos zona norte", 32.50, today, catTransporte, supEnvios, "Efectivo", "Pagado", "4 entregas realizadas", "Familia Mendoza");
        insertSeedExpense(db, "Mantenimiento de batidora industrial", 65.00, today, catMantenimiento, -1, "Tarjeta", "Pendiente", "Cambio de correa y calibración", "Familia Mendoza");
        insertSeedExpense(db, "Lote de lácteos y esencia natural", 112.00, today, catInsumos, supSol, "Transferencia", "Pagado", "Stock para fin de semana", "Familia Mendoza");
    }

    private long insertSeedCategory(SQLiteDatabase db, String name, String desc, double budget, String colorHex) {
        ContentValues cv = new ContentValues();
        cv.put("nombre", name);
        cv.put("descripcion", desc);
        cv.put("presupuesto", budget);
        cv.put("color_hex", colorHex);
        return db.insert(TABLE_CATEGORIES, null, cv);
    }

    private long insertSeedSupplier(SQLiteDatabase db, String name, String phone, String email, String rubro, String address, String notes) {
        ContentValues cv = new ContentValues();
        cv.put("nombre", name);
        cv.put("telefono", phone);
        cv.put("correo", email);
        cv.put("rubro", rubro);
        cv.put("direccion", address);
        cv.put("notas", notes);
        return db.insert(TABLE_SUPPLIERS, null, cv);
    }

    private void insertSeedExpense(SQLiteDatabase db, String title, double amount, String date,
                                   long catId, long supId, String method, String status, String notes, String user) {
        ContentValues cv = new ContentValues();
        cv.put("concepto", title);
        cv.put("monto", amount);
        cv.put("fecha", date);
        if (catId > 0) cv.put("categoria_id", catId);
        if (supId > 0) cv.put("proveedor_id", supId);
        cv.put("metodo_pago", method);
        cv.put("estado", status);
        cv.put("notas", notes);
        cv.put("usuario_registro", user);
        db.insert(TABLE_EXPENSES, null, cv);
    }

    // ==================== USUARIOS (AUTH) ====================

    public boolean emailExists(String email) {
        SQLiteDatabase db = getReadableDatabase();
        try (Cursor c = db.rawQuery("SELECT id FROM " + TABLE_USERS + " WHERE LOWER(correo) = LOWER(?)",
                new String[]{email.trim()})) {
            return c.moveToFirst();
        }
    }

    public long registerUser(User user) {
        SQLiteDatabase db = getWritableDatabase();
        ContentValues cv = new ContentValues();
        cv.put("nombre", user.getFullName().trim());
        cv.put("correo", user.getEmail().trim().toLowerCase());
        cv.put("contrasena", user.getPassword());
        cv.put("emprendimiento", user.getBusinessName().trim());
        cv.put("fecha_creacion", ValidationUtils.getTodayIsoDate());
        return db.insert(TABLE_USERS, null, cv);
    }

    public User loginUser(String email, String password) {
        SQLiteDatabase db = getReadableDatabase();
        try (Cursor c = db.rawQuery(
                "SELECT id, nombre, correo, contrasena, emprendimiento, fecha_creacion FROM " + TABLE_USERS +
                        " WHERE LOWER(correo) = LOWER(?) AND contrasena = ?",
                new String[]{email.trim(), password})) {
            if (c.moveToFirst()) {
                return new User(
                        c.getLong(0),
                        c.getString(1),
                        c.getString(2),
                        c.getString(3),
                        c.getString(4),
                        c.getString(5)
                );
            }
        }
        return null;
    }

    // ==================== CATEGORÍAS CRUD ====================

    public long insertCategory(Category category) {
        SQLiteDatabase db = getWritableDatabase();
        ContentValues cv = new ContentValues();
        cv.put("nombre", category.getName().trim());
        cv.put("descripcion", category.getDescription() == null ? "" : category.getDescription().trim());
        cv.put("presupuesto", category.getMonthlyBudget());
        cv.put("color_hex", TextUtils.isEmpty(category.getColorHex()) ? "#0F766E" : category.getColorHex());
        return db.insert(TABLE_CATEGORIES, null, cv);
    }

    public int updateCategory(Category category) {
        SQLiteDatabase db = getWritableDatabase();
        ContentValues cv = new ContentValues();
        cv.put("nombre", category.getName().trim());
        cv.put("descripcion", category.getDescription() == null ? "" : category.getDescription().trim());
        cv.put("presupuesto", category.getMonthlyBudget());
        cv.put("color_hex", TextUtils.isEmpty(category.getColorHex()) ? "#0F766E" : category.getColorHex());
        return db.update(TABLE_CATEGORIES, cv, "id = ?", new String[]{String.valueOf(category.getId())});
    }

    public int deleteCategory(long id) {
        SQLiteDatabase db = getWritableDatabase();
        return db.delete(TABLE_CATEGORIES, "id = ?", new String[]{String.valueOf(id)});
    }

    public List<Category> getCategories(String query, String filterMode) {
        List<Category> list = new ArrayList<>();
        SQLiteDatabase db = getReadableDatabase();

        StringBuilder sql = new StringBuilder(
                "SELECT c.id, c.nombre, c.descripcion, c.presupuesto, c.color_hex, " +
                        "COALESCE(SUM(g.monto), 0) AS total_gastado " +
                        "FROM " + TABLE_CATEGORIES + " c " +
                        "LEFT JOIN " + TABLE_EXPENSES + " g ON c.id = g.categoria_id "
        );

        List<String> args = new ArrayList<>();
        if (!TextUtils.isEmpty(query)) {
            String like = "%" + query.trim() + "%";
            sql.append("WHERE (c.nombre LIKE ? OR c.descripcion LIKE ?) ");
            args.add(like);
            args.add(like);
        }

        sql.append("GROUP BY c.id, c.nombre, c.descripcion, c.presupuesto, c.color_hex ");

        if ("EXCEDIDAS".equals(filterMode)) {
            sql.append("HAVING c.presupuesto > 0 AND COALESCE(SUM(g.monto), 0) > c.presupuesto ");
        } else if ("DENTRO".equals(filterMode)) {
            sql.append("HAVING c.presupuesto <= 0 OR COALESCE(SUM(g.monto), 0) <= c.presupuesto ");
        }

        sql.append("ORDER BY c.nombre ASC");

        try (Cursor c = db.rawQuery(sql.toString(), args.toArray(new String[0]))) {
            while (c.moveToNext()) {
                list.add(new Category(
                        c.getLong(0),
                        c.getString(1),
                        c.getString(2),
                        c.getDouble(3),
                        c.getString(4),
                        c.getDouble(5)
                ));
            }
        }
        return list;
    }

    // ==================== PROVEEDORES CRUD ====================

    public long insertSupplier(Supplier supplier) {
        SQLiteDatabase db = getWritableDatabase();
        ContentValues cv = new ContentValues();
        cv.put("nombre", supplier.getName().trim());
        cv.put("telefono", supplier.getPhone().trim());
        cv.put("correo", supplier.getEmail() == null ? "" : supplier.getEmail().trim());
        cv.put("rubro", supplier.getCategoryType().trim());
        cv.put("direccion", supplier.getAddress() == null ? "" : supplier.getAddress().trim());
        cv.put("notas", supplier.getNotes() == null ? "" : supplier.getNotes().trim());
        return db.insert(TABLE_SUPPLIERS, null, cv);
    }

    public int updateSupplier(Supplier supplier) {
        SQLiteDatabase db = getWritableDatabase();
        ContentValues cv = new ContentValues();
        cv.put("nombre", supplier.getName().trim());
        cv.put("telefono", supplier.getPhone().trim());
        cv.put("correo", supplier.getEmail() == null ? "" : supplier.getEmail().trim());
        cv.put("rubro", supplier.getCategoryType().trim());
        cv.put("direccion", supplier.getAddress() == null ? "" : supplier.getAddress().trim());
        cv.put("notas", supplier.getNotes() == null ? "" : supplier.getNotes().trim());
        return db.update(TABLE_SUPPLIERS, cv, "id = ?", new String[]{String.valueOf(supplier.getId())});
    }

    public int deleteSupplier(long id) {
        SQLiteDatabase db = getWritableDatabase();
        return db.delete(TABLE_SUPPLIERS, "id = ?", new String[]{String.valueOf(id)});
    }

    public List<Supplier> getSuppliers(String query, String rubroFilter) {
        List<Supplier> list = new ArrayList<>();
        SQLiteDatabase db = getReadableDatabase();

        StringBuilder sql = new StringBuilder(
                "SELECT id, nombre, telefono, correo, rubro, direccion, notas FROM " + TABLE_SUPPLIERS + " WHERE 1=1 "
        );
        List<String> args = new ArrayList<>();

        if (!TextUtils.isEmpty(query)) {
            String like = "%" + query.trim() + "%";
            sql.append("AND (nombre LIKE ? OR telefono LIKE ? OR rubro LIKE ? OR direccion LIKE ? OR notas LIKE ?) ");
            args.add(like);
            args.add(like);
            args.add(like);
            args.add(like);
            args.add(like);
        }

        if (!TextUtils.isEmpty(rubroFilter) && !"Todos".equalsIgnoreCase(rubroFilter)) {
            sql.append("AND LOWER(rubro) = LOWER(?) ");
            args.add(rubroFilter);
        }

        sql.append("ORDER BY nombre ASC");

        try (Cursor c = db.rawQuery(sql.toString(), args.toArray(new String[0]))) {
            while (c.moveToNext()) {
                list.add(new Supplier(
                        c.getLong(0),
                        c.getString(1),
                        c.getString(2),
                        c.getString(3),
                        c.getString(4),
                        c.getString(5),
                        c.getString(6)
                ));
            }
        }
        return list;
    }

    // ==================== GASTOS CRUD ====================

    public long insertExpense(Expense expense) {
        SQLiteDatabase db = getWritableDatabase();
        ContentValues cv = new ContentValues();
        cv.put("concepto", expense.getTitle().trim());
        cv.put("monto", expense.getAmount());
        cv.put("fecha", expense.getDate().trim());
        if (expense.getCategoryId() > 0) {
            cv.put("categoria_id", expense.getCategoryId());
        } else {
            cv.putNull("categoria_id");
        }
        if (expense.getSupplierId() > 0) {
            cv.put("proveedor_id", expense.getSupplierId());
        } else {
            cv.putNull("proveedor_id");
        }
        cv.put("metodo_pago", expense.getPaymentMethod());
        cv.put("estado", expense.getStatus());
        cv.put("notas", expense.getNotes() == null ? "" : expense.getNotes().trim());
        cv.put("usuario_registro", expense.getRecordedBy() == null ? "" : expense.getRecordedBy());
        return db.insert(TABLE_EXPENSES, null, cv);
    }

    public int updateExpense(Expense expense) {
        SQLiteDatabase db = getWritableDatabase();
        ContentValues cv = new ContentValues();
        cv.put("concepto", expense.getTitle().trim());
        cv.put("monto", expense.getAmount());
        cv.put("fecha", expense.getDate().trim());
        if (expense.getCategoryId() > 0) {
            cv.put("categoria_id", expense.getCategoryId());
        } else {
            cv.putNull("categoria_id");
        }
        if (expense.getSupplierId() > 0) {
            cv.put("proveedor_id", expense.getSupplierId());
        } else {
            cv.putNull("proveedor_id");
        }
        cv.put("metodo_pago", expense.getPaymentMethod());
        cv.put("estado", expense.getStatus());
        cv.put("notas", expense.getNotes() == null ? "" : expense.getNotes().trim());
        return db.update(TABLE_EXPENSES, cv, "id = ?", new String[]{String.valueOf(expense.getId())});
    }

    public int deleteExpense(long id) {
        SQLiteDatabase db = getWritableDatabase();
        return db.delete(TABLE_EXPENSES, "id = ?", new String[]{String.valueOf(id)});
    }

    public List<Expense> getExpenses(String query, String statusFilter, long categoryIdFilter) {
        List<Expense> list = new ArrayList<>();
        SQLiteDatabase db = getReadableDatabase();

        StringBuilder sql = new StringBuilder(
                "SELECT g.id, g.concepto, g.monto, g.fecha, " +
                        "COALESCE(g.categoria_id, -1), COALESCE(c.nombre, 'Sin categoría'), COALESCE(c.color_hex, '#64748B'), " +
                        "COALESCE(g.proveedor_id, -1), COALESCE(p.nombre, 'Sin proveedor'), " +
                        "g.metodo_pago, g.estado, g.notas, g.usuario_registro " +
                        "FROM " + TABLE_EXPENSES + " g " +
                        "LEFT JOIN " + TABLE_CATEGORIES + " c ON g.categoria_id = c.id " +
                        "LEFT JOIN " + TABLE_SUPPLIERS + " p ON g.proveedor_id = p.id " +
                        "WHERE 1=1 "
        );

        List<String> args = new ArrayList<>();

        if (!TextUtils.isEmpty(query)) {
            String like = "%" + query.trim() + "%";
            sql.append("AND (g.concepto LIKE ? OR COALESCE(c.nombre, '') LIKE ? OR COALESCE(p.nombre, '') LIKE ? OR g.notas LIKE ?) ");
            args.add(like);
            args.add(like);
            args.add(like);
            args.add(like);
        }

        if (!TextUtils.isEmpty(statusFilter) && !"Todos".equalsIgnoreCase(statusFilter)) {
            sql.append("AND LOWER(g.estado) = LOWER(?) ");
            args.add(statusFilter);
        }

        if (categoryIdFilter > 0) {
            sql.append("AND g.categoria_id = ? ");
            args.add(String.valueOf(categoryIdFilter));
        }

        sql.append("ORDER BY g.fecha DESC, g.id DESC");

        try (Cursor c = db.rawQuery(sql.toString(), args.toArray(new String[0]))) {
            while (c.moveToNext()) {
                Expense e = new Expense();
                e.setId(c.getLong(0));
                e.setTitle(c.getString(1));
                e.setAmount(c.getDouble(2));
                e.setDate(c.getString(3));
                e.setCategoryId(c.getLong(4));
                e.setCategoryName(c.getString(5));
                e.setCategoryColorHex(c.getString(6));
                e.setSupplierId(c.getLong(7));
                e.setSupplierName(c.getString(8));
                e.setPaymentMethod(c.getString(9));
                e.setStatus(c.getString(10));
                e.setNotes(c.getString(11));
                e.setRecordedBy(c.getString(12));
                list.add(e);
            }
        }
        return list;
    }

    // ==================== MÉTRICAS DEL DASHBOARD ====================

    public double getTotalExpenses() {
        return queryScalarDouble("SELECT COALESCE(SUM(monto), 0) FROM " + TABLE_EXPENSES);
    }

    public double getTotalPendingExpenses() {
        return queryScalarDouble("SELECT COALESCE(SUM(monto), 0) FROM " + TABLE_EXPENSES + " WHERE estado = 'Pendiente'");
    }

    public double getTotalMonthlyBudget() {
        return queryScalarDouble("SELECT COALESCE(SUM(presupuesto), 0) FROM " + TABLE_CATEGORIES);
    }

    public int getExpensesCount() {
        return queryScalarInt("SELECT COUNT(*) FROM " + TABLE_EXPENSES);
    }

    public int getCategoriesCount() {
        return queryScalarInt("SELECT COUNT(*) FROM " + TABLE_CATEGORIES);
    }

    public int getSuppliersCount() {
        return queryScalarInt("SELECT COUNT(*) FROM " + TABLE_SUPPLIERS);
    }

    private double queryScalarDouble(String sql) {
        SQLiteDatabase db = getReadableDatabase();
        try (Cursor c = db.rawQuery(sql, null)) {
            if (c.moveToFirst()) {
                return c.getDouble(0);
            }
        }
        return 0.0;
    }

    private int queryScalarInt(String sql) {
        SQLiteDatabase db = getReadableDatabase();
        try (Cursor c = db.rawQuery(sql, null)) {
            if (c.moveToFirst()) {
                return c.getInt(0);
            }
        }
        return 0;
    }
}
