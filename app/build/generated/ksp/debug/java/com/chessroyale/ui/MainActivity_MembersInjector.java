package com.chessroyale.ui;

import com.chessroyale.engine.DualEngineController;
import dagger.MembersInjector;
import dagger.internal.DaggerGenerated;
import dagger.internal.InjectedFieldSignature;
import dagger.internal.QualifierMetadata;
import javax.annotation.processing.Generated;
import javax.inject.Provider;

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
public final class MainActivity_MembersInjector implements MembersInjector<MainActivity> {
  private final Provider<DualEngineController> dualEngineProvider;

  public MainActivity_MembersInjector(Provider<DualEngineController> dualEngineProvider) {
    this.dualEngineProvider = dualEngineProvider;
  }

  public static MembersInjector<MainActivity> create(
      Provider<DualEngineController> dualEngineProvider) {
    return new MainActivity_MembersInjector(dualEngineProvider);
  }

  @Override
  public void injectMembers(MainActivity instance) {
    injectDualEngine(instance, dualEngineProvider.get());
  }

  @InjectedFieldSignature("com.chessroyale.ui.MainActivity.dualEngine")
  public static void injectDualEngine(MainActivity instance, DualEngineController dualEngine) {
    instance.dualEngine = dualEngine;
  }
}
