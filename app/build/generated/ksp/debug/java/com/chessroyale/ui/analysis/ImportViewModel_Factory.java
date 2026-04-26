package com.chessroyale.ui.analysis;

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
public final class ImportViewModel_Factory implements Factory<ImportViewModel> {
  @Override
  public ImportViewModel get() {
    return newInstance();
  }

  public static ImportViewModel_Factory create() {
    return InstanceHolder.INSTANCE;
  }

  public static ImportViewModel newInstance() {
    return new ImportViewModel();
  }

  private static final class InstanceHolder {
    private static final ImportViewModel_Factory INSTANCE = new ImportViewModel_Factory();
  }
}
