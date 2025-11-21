/*
 * Decompiled with CFR 0.0.
 * 
 * Could not load the following classes:
 *  android.util.Log
 *  io.realm.DynamicRealm
 *  io.realm.RealmMigration
 *  io.realm.RealmSchema
 *  java.lang.IllegalStateException
 *  java.lang.Object
 *  java.lang.String
 *  java.util.Locale
 */
package com.kerumitbsl.taskorganiser.functionalclasses;

import android.util.Log;
import io.realm.DynamicRealm;
import io.realm.RealmMigration;
import io.realm.RealmSchema;

import java.util.Locale;

public class DatabaseMigration implements RealmMigration {
    public void migrate(DynamicRealm dynamicRealm, long oldVersion, long newVersion) {

        RealmSchema schema = dynamicRealm.getSchema();

        /*dynamicRealm.getSchema();
        Log.d((String)"MyLogs", (String)("\u0422\u0435\u043a\u0443\u0449\u0430\u044f \u0432\u0435\u0440\u0441\u0438\u044f \u0440\u0435\u0430\u043b\u043c\u0430: " + oldVersion));
        long l3 = oldVersion + 1L;
        if (l3 >= newVersion) {
            return;
        }
        Locale locale = Locale.US;
        Object[] arrobject = new Object[]{l3, newVersion};
        throw new IllegalStateException(String.format((Locale)locale, (String)"Migration missing from v%d to v%d", (Object[])arrobject));*/
    }
}

