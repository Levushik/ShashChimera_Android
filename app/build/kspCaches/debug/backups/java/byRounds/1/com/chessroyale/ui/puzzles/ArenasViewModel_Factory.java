package com.chessroyale.ui.puzzles;

import dagger.internal.DaggerGenerated;
import dagger.internal.Factory;
import dagger.internal.QualifierMetadata;
import dagger.internal.ScopeMetadata;
import javax.annotation.processing.Generated;

@ScopeMetadata
@QualifierMetadata
@DaggerGenerated
@Generated(
    value = "dagger.internal.codegen.ComponentProcessor",
    comments = "https://dagger.dev"
)
@SuppressWarnings({
    "unchecked",
    "rawtypes",
    "KotlinInternal",
    "KotlinInternalInJava"
})
public final class ArenasViewModel_Factory implements Factory<ArenasViewModel> {
  @Override
  public ArenasViewModel get() {
    return newInstance();
  }

  public static ArenasViewModel_Factory create() {
    return InstanceHolder.INSTANCE;
  }

  public static ArenasViewModel newInstance() {
    return new ArenasViewModel();
  }

  private static final class InstanceHolder {
    private static final ArenasViewModel_Factory INSTANCE = new ArenasViewModel_Factory();
  }
}
