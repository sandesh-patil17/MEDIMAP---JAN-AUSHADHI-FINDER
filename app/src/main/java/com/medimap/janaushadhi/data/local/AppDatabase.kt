package com.medimap.janaushadhi.data.local

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import androidx.sqlite.db.SupportSQLiteDatabase
import com.medimap.janaushadhi.data.local.dao.MedicineDao
import com.medimap.janaushadhi.data.local.dao.ReminderDao
import com.medimap.janaushadhi.data.local.dao.StockRequestDao
import com.medimap.janaushadhi.data.local.entities.MedicineEntity
import com.medimap.janaushadhi.data.local.entities.ReminderEntity
import com.medimap.janaushadhi.data.local.entities.StockRequestEntity
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch

@Database(
    entities = [MedicineEntity::class, ReminderEntity::class, StockRequestEntity::class],
    version = 1,
    exportSchema = false
)
abstract class AppDatabase : RoomDatabase() {

    abstract fun medicineDao(): MedicineDao
    abstract fun reminderDao(): ReminderDao
    abstract fun stockRequestDao(): StockRequestDao

    companion object {
        @Volatile private var INSTANCE: AppDatabase? = null

        fun getInstance(context: Context): AppDatabase {
            return INSTANCE ?: synchronized(this) {
                Room.databaseBuilder(
                    context.applicationContext,
                    AppDatabase::class.java,
                    "jan_aushadhi.db"
                )
                .addCallback(object : Callback() {
                    override fun onCreate(db: SupportSQLiteDatabase) {
                        super.onCreate(db)
                        INSTANCE?.let { database ->
                            CoroutineScope(Dispatchers.IO).launch {
                                database.medicineDao().insertAll(SEED_MEDICINES)
                            }
                        }
                    }
                })
                .build()
                .also { INSTANCE = it }
            }
        }

        // ── 50+ seed medicines ─────────────────────────────────────────────
        val SEED_MEDICINES = listOf(
            // Analgesics
            MedicineEntity(brandName="Crocin 650mg",    genericName="Paracetamol 650mg",    salt="Paracetamol",          category="Analgesic",       brandedPrice=34.0,  genericPrice=5.0,  dosageStrength="650mg"),
            MedicineEntity(brandName="Calpol 500mg",    genericName="Paracetamol 500mg",    salt="Paracetamol",          category="Analgesic",       brandedPrice=28.0,  genericPrice=4.0,  dosageStrength="500mg"),
            MedicineEntity(brandName="Brufen 400mg",    genericName="Ibuprofen 400mg",      salt="Ibuprofen",            category="Analgesic",       brandedPrice=42.0,  genericPrice=8.0,  dosageStrength="400mg"),
            MedicineEntity(brandName="Combiflam",       genericName="Ibuprofen+Paracetamol",salt="Ibuprofen+Paracetamol",category="Analgesic",       brandedPrice=55.0,  genericPrice=10.0, dosageStrength="400mg+325mg"),
            MedicineEntity(brandName="Voveran 50mg",    genericName="Diclofenac 50mg",      salt="Diclofenac Sodium",    category="Analgesic",       brandedPrice=38.0,  genericPrice=7.0,  dosageStrength="50mg"),
            MedicineEntity(brandName="Ultracet",        genericName="Tramadol+Paracetamol", salt="Tramadol+Paracetamol", category="Analgesic",       brandedPrice=98.0,  genericPrice=18.0, dosageStrength="37.5mg+325mg"),

            // Antibiotics
            MedicineEntity(brandName="Augmentin 625",   genericName="Amoxicillin+Clavulanate",salt="Amoxicillin+Clavulanic Acid",category="Antibiotic",brandedPrice=210.0,genericPrice=38.0,dosageStrength="625mg"),
            MedicineEntity(brandName="Azithral 500",    genericName="Azithromycin 500mg",   salt="Azithromycin",         category="Antibiotic",      brandedPrice=135.0, genericPrice=22.0, dosageStrength="500mg"),
            MedicineEntity(brandName="Cifran 500mg",    genericName="Ciprofloxacin 500mg",  salt="Ciprofloxacin",        category="Antibiotic",      brandedPrice=88.0,  genericPrice=14.0, dosageStrength="500mg"),
            MedicineEntity(brandName="Zenflox 400mg",   genericName="Ofloxacin 400mg",      salt="Ofloxacin",            category="Antibiotic",      brandedPrice=76.0,  genericPrice=12.0, dosageStrength="400mg"),
            MedicineEntity(brandName="Doxybact 100mg",  genericName="Doxycycline 100mg",    salt="Doxycycline",          category="Antibiotic",      brandedPrice=62.0,  genericPrice=9.0,  dosageStrength="100mg"),
            MedicineEntity(brandName="Clavam 625mg",    genericName="Co-Amoxiclav 625mg",   salt="Amoxicillin+Clavulanate",category="Antibiotic",   brandedPrice=195.0, genericPrice=35.0, dosageStrength="625mg"),
            MedicineEntity(brandName="Metrogyl 400mg",  genericName="Metronidazole 400mg",  salt="Metronidazole",        category="Antibiotic",      brandedPrice=32.0,  genericPrice=5.0,  dosageStrength="400mg"),

            // Antihypertensives
            MedicineEntity(brandName="Amlip 5mg",       genericName="Amlodipine 5mg",       salt="Amlodipine",           category="Antihypertensive",brandedPrice=72.0,  genericPrice=12.0, dosageStrength="5mg"),
            MedicineEntity(brandName="Telma 40mg",      genericName="Telmisartan 40mg",     salt="Telmisartan",          category="Antihypertensive",brandedPrice=145.0, genericPrice=25.0, dosageStrength="40mg"),
            MedicineEntity(brandName="Stamlo 5mg",      genericName="Amlodipine 5mg",       salt="Amlodipine",           category="Antihypertensive",brandedPrice=68.0,  genericPrice=12.0, dosageStrength="5mg"),
            MedicineEntity(brandName="Atenolol 50mg",   genericName="Atenolol 50mg",        salt="Atenolol",             category="Antihypertensive",brandedPrice=48.0,  genericPrice=8.0,  dosageStrength="50mg"),
            MedicineEntity(brandName="Cardace 2.5mg",   genericName="Ramipril 2.5mg",       salt="Ramipril",             category="Antihypertensive",brandedPrice=88.0,  genericPrice=15.0, dosageStrength="2.5mg"),
            MedicineEntity(brandName="Losartan 50mg",   genericName="Losartan 50mg",        salt="Losartan Potassium",   category="Antihypertensive",brandedPrice=95.0,  genericPrice=16.0, dosageStrength="50mg"),
            MedicineEntity(brandName="Minipress 5mg",   genericName="Prazosin 5mg",         salt="Prazosin HCL",         category="Antihypertensive",brandedPrice=82.0,  genericPrice=14.0, dosageStrength="5mg"),

            // Antidiabetics
            MedicineEntity(brandName="Glycomet 500mg",  genericName="Metformin 500mg",      salt="Metformin HCL",        category="Antidiabetic",    brandedPrice=55.0,  genericPrice=9.0,  dosageStrength="500mg"),
            MedicineEntity(brandName="Glucophage 1g",   genericName="Metformin 1000mg",     salt="Metformin HCL",        category="Antidiabetic",    brandedPrice=88.0,  genericPrice=15.0, dosageStrength="1000mg"),
            MedicineEntity(brandName="Glynase 5mg",     genericName="Glipizide 5mg",        salt="Glipizide",            category="Antidiabetic",    brandedPrice=62.0,  genericPrice=10.0, dosageStrength="5mg"),
            MedicineEntity(brandName="Amaryl 1mg",      genericName="Glimepiride 1mg",      salt="Glimepiride",          category="Antidiabetic",    brandedPrice=75.0,  genericPrice=12.0, dosageStrength="1mg"),
            MedicineEntity(brandName="Januvia 100mg",   genericName="Sitagliptin 100mg",    salt="Sitagliptin",          category="Antidiabetic",    brandedPrice=320.0, genericPrice=55.0, dosageStrength="100mg"),
            MedicineEntity(brandName="Vildagliptin 50", genericName="Vildagliptin 50mg",    salt="Vildagliptin",         category="Antidiabetic",    brandedPrice=285.0, genericPrice=48.0, dosageStrength="50mg"),

            // Antacids / GI
            MedicineEntity(brandName="Pantocid 40mg",   genericName="Pantoprazole 40mg",    salt="Pantoprazole",         category="Antacid",         brandedPrice=78.0,  genericPrice=13.0, dosageStrength="40mg"),
            MedicineEntity(brandName="Omez 20mg",       genericName="Omeprazole 20mg",      salt="Omeprazole",           category="Antacid",         brandedPrice=65.0,  genericPrice=10.0, dosageStrength="20mg"),
            MedicineEntity(brandName="Ranitidine 150mg",genericName="Ranitidine 150mg",     salt="Ranitidine HCL",       category="Antacid",         brandedPrice=28.0,  genericPrice=4.5,  dosageStrength="150mg"),
            MedicineEntity(brandName="Nexpro 40mg",     genericName="Esomeprazole 40mg",    salt="Esomeprazole",         category="Antacid",         brandedPrice=95.0,  genericPrice=16.0, dosageStrength="40mg"),
            MedicineEntity(brandName="Mucaine Gel",     genericName="Antacid Suspension",   salt="Aluminum+Magnesium",   category="Antacid",         brandedPrice=88.0,  genericPrice=22.0, dosageStrength="200ml"),
            MedicineEntity(brandName="Domperi 10mg",    genericName="Domperidone 10mg",     salt="Domperidone",          category="Antacid",         brandedPrice=42.0,  genericPrice=7.0,  dosageStrength="10mg"),

            // Vitamins / Supplements
            MedicineEntity(brandName="Revital H",       genericName="Multivitamin+Minerals",salt="Multivitamin",         category="Vitamin",         brandedPrice=385.0, genericPrice=65.0, dosageStrength="30 capsules"),
            MedicineEntity(brandName="Calcirol 60K",    genericName="Vitamin D3 60000IU",   salt="Cholecalciferol",      category="Vitamin",         brandedPrice=95.0,  genericPrice=18.0, dosageStrength="60000 IU"),
            MedicineEntity(brandName="Limcee 500mg",    genericName="Vitamin C 500mg",      salt="Ascorbic Acid",        category="Vitamin",         brandedPrice=38.0,  genericPrice=6.0,  dosageStrength="500mg"),
            MedicineEntity(brandName="Becosules",       genericName="Vitamin B Complex",    salt="B-Complex+Vit C",      category="Vitamin",         brandedPrice=62.0,  genericPrice=10.0, dosageStrength="30 capsules"),
            MedicineEntity(brandName="Shelcal 500mg",   genericName="Calcium+Vit D3",       salt="Calcium Carbonate+D3", category="Vitamin",         brandedPrice=115.0, genericPrice=20.0, dosageStrength="500mg"),
            MedicineEntity(brandName="Zincovit",        genericName="Zinc+Multivitamin",    salt="Zinc Sulphate+Vitamins",category="Vitamin",        brandedPrice=145.0, genericPrice=25.0, dosageStrength="15 tablets"),

            // Antiallergics
            MedicineEntity(brandName="Allegra 120mg",   genericName="Fexofenadine 120mg",   salt="Fexofenadine HCL",     category="Antiallergic",    brandedPrice=148.0, genericPrice=26.0, dosageStrength="120mg"),
            MedicineEntity(brandName="Cetrizine 10mg",  genericName="Cetirizine 10mg",      salt="Cetirizine HCL",       category="Antiallergic",    brandedPrice=32.0,  genericPrice=5.0,  dosageStrength="10mg"),
            MedicineEntity(brandName="Montair 10mg",    genericName="Montelukast 10mg",     salt="Montelukast",          category="Antiallergic",    brandedPrice=145.0, genericPrice=24.0, dosageStrength="10mg"),
            MedicineEntity(brandName="Levocet 5mg",     genericName="Levocetirizine 5mg",   salt="Levocetirizine",       category="Antiallergic",    brandedPrice=58.0,  genericPrice=9.0,  dosageStrength="5mg"),

            // Cholesterol
            MedicineEntity(brandName="Storvas 10mg",    genericName="Atorvastatin 10mg",    salt="Atorvastatin",         category="Cholesterol",     brandedPrice=98.0,  genericPrice=16.0, dosageStrength="10mg"),
            MedicineEntity(brandName="Rozucor 10mg",    genericName="Rosuvastatin 10mg",    salt="Rosuvastatin",         category="Cholesterol",     brandedPrice=125.0, genericPrice=22.0, dosageStrength="10mg"),
            MedicineEntity(brandName="Lipitor 20mg",    genericName="Atorvastatin 20mg",    salt="Atorvastatin",         category="Cholesterol",     brandedPrice=185.0, genericPrice=32.0, dosageStrength="20mg"),

            // Thyroid
            MedicineEntity(brandName="Thyronorm 50mcg", genericName="Levothyroxine 50mcg",  salt="Levothyroxine Sodium", category="Thyroid",         brandedPrice=68.0,  genericPrice=11.0, dosageStrength="50mcg"),
            MedicineEntity(brandName="Eltroxin 100mcg", genericName="Levothyroxine 100mcg", salt="Levothyroxine Sodium", category="Thyroid",         brandedPrice=88.0,  genericPrice=15.0, dosageStrength="100mcg"),

            // Respiratory
            MedicineEntity(brandName="Asthalin 100mcg", genericName="Salbutamol Inhaler",   salt="Salbutamol",           category="Respiratory",     brandedPrice=145.0, genericPrice=28.0, dosageStrength="100mcg/dose"),
            MedicineEntity(brandName="Budecort 200",    genericName="Budesonide 200mcg",    salt="Budesonide",           category="Respiratory",     brandedPrice=320.0, genericPrice=58.0, dosageStrength="200mcg"),
            MedicineEntity(brandName="Deriphyllin",     genericName="Etophylline+Theophylline",salt="Etophylline+Theophylline",category="Respiratory",brandedPrice=42.0, genericPrice=7.0,  dosageStrength="77mg+23mg"),

            // Dermatology
            MedicineEntity(brandName="Betnovate-N",     genericName="Betamethasone Cream",  salt="Betamethasone+Neomycin",category="Dermatology",    brandedPrice=65.0,  genericPrice=12.0, dosageStrength="20g"),
            MedicineEntity(brandName="Soframycin",      genericName="Framycetin Cream",     salt="Framycetin",           category="Dermatology",     brandedPrice=55.0,  genericPrice=9.0,  dosageStrength="25g"),
            MedicineEntity(brandName="Candid Cream",    genericName="Clotrimazole Cream",   salt="Clotrimazole",         category="Dermatology",     brandedPrice=48.0,  genericPrice=8.0,  dosageStrength="15g"),
        )
    }
}
