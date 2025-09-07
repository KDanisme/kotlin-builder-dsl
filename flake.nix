{
  outputs =
    inputs:
    inputs.flake-parts.lib.mkFlake { inherit inputs; } {
      systems = [ "x86_64-linux" ];
      imports = [

        inputs.flake-root.flakeModule
        inputs.treefmt-nix.flakeModule
        inputs.git-hooks.flakeModule
      ];
      perSystem =
        {
          pkgs,
          system,
          config,
          self',
          ...
        }:
        {
          _module.args.pkgs = import inputs.nixpkgs {
            inherit system;
            config.allowUnfree = true;
            overlays = [
              (_self: super: {
                jdk = super.graalvmPackages.graalvm-oracle_24;
                jre = super.graalvmPackages.graalvm-oracle_24;
                jdk21 = super.graalvmPackages.graalvm-oracle_24;
                gradle = super.gradle_9;
              })
            ];
          };
          pre-commit.settings.hooks.treefmt.enable = true;
          treefmt.config = {
            inherit (config.flake-root) projectRootFile;
            flakeCheck = false;
            programs = {
              nixfmt.enable = true;
              # shellcheck.enable = true;
              prettier.enable = true;
              ktlint.enable = true;
            };
          };
          devShells.default = pkgs.mkShellNoCC {
            inputsFrom = [
              config.pre-commit.devShell
              config.treefmt.build.devShell
            ];
            packages = [
              pkgs.gradle
              pkgs.jdk
            ];
            shellHook = ''
              export _JAVA_OPTIONS="$_JAVA_OPTIONS -Dorg.gradle.java.home=${pkgs.jdk} -Didea.gradle.home=${pkgs.gradle}/lib/gradle"
            '';
          };
        };
    };
  inputs = {
    nixpkgs.url = "nixpkgs/nixpkgs-unstable";
    treefmt-nix = {
      url = "github:numtide/treefmt-nix";
      inputs.nixpkgs.follows = "nixpkgs";
    };
    flake-parts.url = "github:hercules-ci/flake-parts";
    flake-root.url = "github:srid/flake-root";
    git-hooks = {
      url = "github:cachix/git-hooks.nix";
      inputs.nixpkgs.follows = "nixpkgs";
    };
  };
}
