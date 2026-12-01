package com.risefit.app.data.local;

import android.database.Cursor;
import android.os.CancellationSignal;
import androidx.annotation.NonNull;
import androidx.room.CoroutinesRoom;
import androidx.room.EntityInsertionAdapter;
import androidx.room.RoomDatabase;
import androidx.room.RoomSQLiteQuery;
import androidx.room.SharedSQLiteStatement;
import androidx.room.util.CursorUtil;
import androidx.room.util.DBUtil;
import androidx.sqlite.db.SupportSQLiteStatement;
import java.lang.Class;
import java.lang.Exception;
import java.lang.Object;
import java.lang.Override;
import java.lang.String;
import java.lang.SuppressWarnings;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.concurrent.Callable;
import javax.annotation.processing.Generated;
import kotlin.Unit;
import kotlin.coroutines.Continuation;
import kotlinx.coroutines.flow.Flow;

@Generated("androidx.room.RoomProcessor")
@SuppressWarnings({"unchecked", "deprecation"})
public final class FoodDao_Impl implements FoodDao {
  private final RoomDatabase __db;

  private final EntityInsertionAdapter<FoodEntity> __insertionAdapterOfFoodEntity;

  private final SharedSQLiteStatement __preparedStmtOfClearAllFoods;

  public FoodDao_Impl(@NonNull final RoomDatabase __db) {
    this.__db = __db;
    this.__insertionAdapterOfFoodEntity = new EntityInsertionAdapter<FoodEntity>(__db) {
      @Override
      @NonNull
      protected String createQuery() {
        return "INSERT OR REPLACE INTO `foods` (`id`,`name`,`mealTime`,`goal`,`macroProfile`,`caloriesKkal`,`proteinGram`,`carbsGram`,`fatGram`,`description`,`ruleTag`) VALUES (nullif(?, 0),?,?,?,?,?,?,?,?,?,?)";
      }

      @Override
      protected void bind(@NonNull final SupportSQLiteStatement statement,
          @NonNull final FoodEntity entity) {
        statement.bindLong(1, entity.getId());
        statement.bindString(2, entity.getName());
        statement.bindString(3, entity.getMealTime());
        statement.bindString(4, entity.getGoal());
        statement.bindString(5, entity.getMacroProfile());
        statement.bindLong(6, entity.getCaloriesKkal());
        statement.bindLong(7, entity.getProteinGram());
        statement.bindLong(8, entity.getCarbsGram());
        statement.bindLong(9, entity.getFatGram());
        statement.bindString(10, entity.getDescription());
        statement.bindString(11, entity.getRuleTag());
      }
    };
    this.__preparedStmtOfClearAllFoods = new SharedSQLiteStatement(__db) {
      @Override
      @NonNull
      public String createQuery() {
        final String _query = "DELETE FROM foods";
        return _query;
      }
    };
  }

  @Override
  public Object insertAll(final List<FoodEntity> foods,
      final Continuation<? super Unit> $completion) {
    return CoroutinesRoom.execute(__db, true, new Callable<Unit>() {
      @Override
      @NonNull
      public Unit call() throws Exception {
        __db.beginTransaction();
        try {
          __insertionAdapterOfFoodEntity.insert(foods);
          __db.setTransactionSuccessful();
          return Unit.INSTANCE;
        } finally {
          __db.endTransaction();
        }
      }
    }, $completion);
  }

  @Override
  public Object clearAllFoods(final Continuation<? super Unit> $completion) {
    return CoroutinesRoom.execute(__db, true, new Callable<Unit>() {
      @Override
      @NonNull
      public Unit call() throws Exception {
        final SupportSQLiteStatement _stmt = __preparedStmtOfClearAllFoods.acquire();
        try {
          __db.beginTransaction();
          try {
            _stmt.executeUpdateDelete();
            __db.setTransactionSuccessful();
            return Unit.INSTANCE;
          } finally {
            __db.endTransaction();
          }
        } finally {
          __preparedStmtOfClearAllFoods.release(_stmt);
        }
      }
    }, $completion);
  }

  @Override
  public Flow<List<FoodEntity>> observeAllFoods() {
    final String _sql = "SELECT * FROM foods";
    final RoomSQLiteQuery _statement = RoomSQLiteQuery.acquire(_sql, 0);
    return CoroutinesRoom.createFlow(__db, false, new String[] {"foods"}, new Callable<List<FoodEntity>>() {
      @Override
      @NonNull
      public List<FoodEntity> call() throws Exception {
        final Cursor _cursor = DBUtil.query(__db, _statement, false, null);
        try {
          final int _cursorIndexOfId = CursorUtil.getColumnIndexOrThrow(_cursor, "id");
          final int _cursorIndexOfName = CursorUtil.getColumnIndexOrThrow(_cursor, "name");
          final int _cursorIndexOfMealTime = CursorUtil.getColumnIndexOrThrow(_cursor, "mealTime");
          final int _cursorIndexOfGoal = CursorUtil.getColumnIndexOrThrow(_cursor, "goal");
          final int _cursorIndexOfMacroProfile = CursorUtil.getColumnIndexOrThrow(_cursor, "macroProfile");
          final int _cursorIndexOfCaloriesKkal = CursorUtil.getColumnIndexOrThrow(_cursor, "caloriesKkal");
          final int _cursorIndexOfProteinGram = CursorUtil.getColumnIndexOrThrow(_cursor, "proteinGram");
          final int _cursorIndexOfCarbsGram = CursorUtil.getColumnIndexOrThrow(_cursor, "carbsGram");
          final int _cursorIndexOfFatGram = CursorUtil.getColumnIndexOrThrow(_cursor, "fatGram");
          final int _cursorIndexOfDescription = CursorUtil.getColumnIndexOrThrow(_cursor, "description");
          final int _cursorIndexOfRuleTag = CursorUtil.getColumnIndexOrThrow(_cursor, "ruleTag");
          final List<FoodEntity> _result = new ArrayList<FoodEntity>(_cursor.getCount());
          while (_cursor.moveToNext()) {
            final FoodEntity _item;
            final long _tmpId;
            _tmpId = _cursor.getLong(_cursorIndexOfId);
            final String _tmpName;
            _tmpName = _cursor.getString(_cursorIndexOfName);
            final String _tmpMealTime;
            _tmpMealTime = _cursor.getString(_cursorIndexOfMealTime);
            final String _tmpGoal;
            _tmpGoal = _cursor.getString(_cursorIndexOfGoal);
            final String _tmpMacroProfile;
            _tmpMacroProfile = _cursor.getString(_cursorIndexOfMacroProfile);
            final int _tmpCaloriesKkal;
            _tmpCaloriesKkal = _cursor.getInt(_cursorIndexOfCaloriesKkal);
            final int _tmpProteinGram;
            _tmpProteinGram = _cursor.getInt(_cursorIndexOfProteinGram);
            final int _tmpCarbsGram;
            _tmpCarbsGram = _cursor.getInt(_cursorIndexOfCarbsGram);
            final int _tmpFatGram;
            _tmpFatGram = _cursor.getInt(_cursorIndexOfFatGram);
            final String _tmpDescription;
            _tmpDescription = _cursor.getString(_cursorIndexOfDescription);
            final String _tmpRuleTag;
            _tmpRuleTag = _cursor.getString(_cursorIndexOfRuleTag);
            _item = new FoodEntity(_tmpId,_tmpName,_tmpMealTime,_tmpGoal,_tmpMacroProfile,_tmpCaloriesKkal,_tmpProteinGram,_tmpCarbsGram,_tmpFatGram,_tmpDescription,_tmpRuleTag);
            _result.add(_item);
          }
          return _result;
        } finally {
          _cursor.close();
        }
      }

      @Override
      protected void finalize() {
        _statement.release();
      }
    });
  }

  @Override
  public Object getFoodsByGoalAndMealTime(final String mealTime, final String goal,
      final Continuation<? super List<FoodEntity>> $completion) {
    final String _sql = "SELECT * FROM foods WHERE mealTime = ? AND goal LIKE ? ORDER BY caloriesKkal ASC";
    final RoomSQLiteQuery _statement = RoomSQLiteQuery.acquire(_sql, 2);
    int _argIndex = 1;
    _statement.bindString(_argIndex, mealTime);
    _argIndex = 2;
    _statement.bindString(_argIndex, goal);
    final CancellationSignal _cancellationSignal = DBUtil.createCancellationSignal();
    return CoroutinesRoom.execute(__db, false, _cancellationSignal, new Callable<List<FoodEntity>>() {
      @Override
      @NonNull
      public List<FoodEntity> call() throws Exception {
        final Cursor _cursor = DBUtil.query(__db, _statement, false, null);
        try {
          final int _cursorIndexOfId = CursorUtil.getColumnIndexOrThrow(_cursor, "id");
          final int _cursorIndexOfName = CursorUtil.getColumnIndexOrThrow(_cursor, "name");
          final int _cursorIndexOfMealTime = CursorUtil.getColumnIndexOrThrow(_cursor, "mealTime");
          final int _cursorIndexOfGoal = CursorUtil.getColumnIndexOrThrow(_cursor, "goal");
          final int _cursorIndexOfMacroProfile = CursorUtil.getColumnIndexOrThrow(_cursor, "macroProfile");
          final int _cursorIndexOfCaloriesKkal = CursorUtil.getColumnIndexOrThrow(_cursor, "caloriesKkal");
          final int _cursorIndexOfProteinGram = CursorUtil.getColumnIndexOrThrow(_cursor, "proteinGram");
          final int _cursorIndexOfCarbsGram = CursorUtil.getColumnIndexOrThrow(_cursor, "carbsGram");
          final int _cursorIndexOfFatGram = CursorUtil.getColumnIndexOrThrow(_cursor, "fatGram");
          final int _cursorIndexOfDescription = CursorUtil.getColumnIndexOrThrow(_cursor, "description");
          final int _cursorIndexOfRuleTag = CursorUtil.getColumnIndexOrThrow(_cursor, "ruleTag");
          final List<FoodEntity> _result = new ArrayList<FoodEntity>(_cursor.getCount());
          while (_cursor.moveToNext()) {
            final FoodEntity _item;
            final long _tmpId;
            _tmpId = _cursor.getLong(_cursorIndexOfId);
            final String _tmpName;
            _tmpName = _cursor.getString(_cursorIndexOfName);
            final String _tmpMealTime;
            _tmpMealTime = _cursor.getString(_cursorIndexOfMealTime);
            final String _tmpGoal;
            _tmpGoal = _cursor.getString(_cursorIndexOfGoal);
            final String _tmpMacroProfile;
            _tmpMacroProfile = _cursor.getString(_cursorIndexOfMacroProfile);
            final int _tmpCaloriesKkal;
            _tmpCaloriesKkal = _cursor.getInt(_cursorIndexOfCaloriesKkal);
            final int _tmpProteinGram;
            _tmpProteinGram = _cursor.getInt(_cursorIndexOfProteinGram);
            final int _tmpCarbsGram;
            _tmpCarbsGram = _cursor.getInt(_cursorIndexOfCarbsGram);
            final int _tmpFatGram;
            _tmpFatGram = _cursor.getInt(_cursorIndexOfFatGram);
            final String _tmpDescription;
            _tmpDescription = _cursor.getString(_cursorIndexOfDescription);
            final String _tmpRuleTag;
            _tmpRuleTag = _cursor.getString(_cursorIndexOfRuleTag);
            _item = new FoodEntity(_tmpId,_tmpName,_tmpMealTime,_tmpGoal,_tmpMacroProfile,_tmpCaloriesKkal,_tmpProteinGram,_tmpCarbsGram,_tmpFatGram,_tmpDescription,_tmpRuleTag);
            _result.add(_item);
          }
          return _result;
        } finally {
          _cursor.close();
          _statement.release();
        }
      }
    }, $completion);
  }

  @NonNull
  public static List<Class<?>> getRequiredConverters() {
    return Collections.emptyList();
  }
}
