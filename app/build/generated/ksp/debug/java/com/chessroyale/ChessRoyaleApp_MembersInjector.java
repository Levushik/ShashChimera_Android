package com.chessroyale;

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
public final class ChessRoyaleApp_MembersInjector implements MembersInjector<ChessRoyaleApp> {
  private final Provider<DualEngineController> dualEngineProvider;

  public ChessRoyaleApp_MembersInjector(Provider<DualEngineController> dualEngineProvider) {
    this.dualEngineProvider = dualEngineProvider;
  }

  public static MembersInjector<ChessRoyaleApp> create(
      Provider<DualEngineController> dualEngineProvider) {
    return new ChessRoyaleApp_MembersInjector(dualEngineProvider);
  }

  @Override
  public void injectMembers(ChessRoyaleApp instance) {
    injectDualEngine(instance, dualEngineProvider.get());
  }

  @InjectedFieldSignature("com.chessroyale.ChessRoyaleApp.dualEngine")
  public static void injectDualEngine(ChessRoyaleApp instance, DualEngineController dualEngine) {
    instance.dualEngine = dualEngine;
  }
}
