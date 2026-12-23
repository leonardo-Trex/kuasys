{
  description = "DevShell para backend Java Quarkus com Maven";

  inputs = {
    nixpkgs.url = "github:NixOS/nixpkgs/nixos-unstable";
  };

  outputs =
    { self, nixpkgs }:
    let
      system = "x86_64-linux";
      pkgs = nixpkgs.legacyPackages.${system};

      # Define o JDK base para todo o ambiente
      jdk = pkgs.jdk25;

      # Sobrescreve o maven para rodar com o mesmo JDK
      maven = pkgs.maven.override { jdk_headless = jdk; };
    in
    {
      devShells.${system}.default = pkgs.mkShell {
        packages = [
          jdk
          maven
        ];

        env = {
          JAVA_HOME = "${jdk}";
        };

        shellHook = ''
          echo "Quarkus DevShell carregado:"
          java -version
          mvn -version
        '';
      };
    };
}
