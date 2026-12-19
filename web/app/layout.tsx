import type { Metadata } from "next";
import "./globals.css";

export const metadata: Metadata = {
  title: "LanzaGit",
  description: "Prepara carpetas y archivos ZIP para publicarlos en GitHub."
};

export default function RootLayout({ children }: Readonly<{ children: React.ReactNode }>) {
  return <html lang="es"><body>{children}</body></html>;
}
