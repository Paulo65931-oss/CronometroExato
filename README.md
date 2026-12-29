# Cronômetro Exato (projeto inicial Android)

Projeto Android Studio em Kotlin. A interface permite ativar uma sessão de reconhecimento de voz; o comando esperado é, por exemplo, **“Cronômetro, 30 segundos”**, **“Cronômetro, 2 minutos”** ou **“Cronômetro, 1 hora”**.

## Abrir e compilar
1. Instale o Android Studio.
2. Abra a pasta `CronometroExato`.
3. Aguarde a sincronização do Gradle.
4. Conecte um aparelho Android, habilite a depuração USB e execute o app.

## Limitações importantes
- Este é um protótipo-fonte, não um APK instalado ou testado em todos os aparelhos.
- A ativação por voz não é uma palavra de ativação do sistema. Primeiro é necessário abrir o app e tocar em **Ativar comando de voz**.
- O Android, o fabricante e o serviço de reconhecimento podem interromper ou limitar sessões contínuas de microfone, especialmente com a tela bloqueada. Portanto, a escuta permanente tipo “Ok Google” não é garantida por este protótipo.
- A contagem usa `SystemClock.elapsedRealtime()`/`CountDownTimer`, que é monotônico e não depende de a tela permanecer ligada. O Android pode, contudo, encerrar processos em condições extremas; uma versão de produção deve usar `AlarmManager` para garantir o disparo do alarme após suspensão/reinicialização, além de tratar permissões e restrições específicas de cada versão.
- A interpretação de voz neste protótipo reconhece números em algarismos no resultado (por exemplo, “30 segundos”). Números falados por extenso podem exigir uma camada adicional de interpretação.
- Para publicar ou distribuir, é necessário testar em seu modelo de celular e revisar permissões, política de microfone e comportamento em segundo plano.

## Precisão
O temporizador agenda o fim pelo relógio monotônico do Android, em vez de contar visualmente os segundos. O aviso é disparado quando o prazo é atingido; o instante em que o som é efetivamente ouvido pode variar por latência do sistema/áudio.
