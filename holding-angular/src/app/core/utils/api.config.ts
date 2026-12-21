export const NODES_CONFIG = {
  // PC donde corre el Backend (API REST / Spring Boot)
  backendIp: '192.168.1.209',
  backendPort: 8080,

  // PC donde corre el Frontend Angular (ej. PC1)
  // Si abrís desde otra PC de la red, poné aquí la IP de la PC con Angular
  angularFrontIp: 'localhost',
  angularFrontPort: 4200,

  // PC donde corre el Frontend de Java (ej. otra PC distinta a PC1)
  // Cambiá esta IP por la de la máquina donde el profesor levante el front Java
  javaFrontIp: '192.168.1.191',
  javaFrontPort: 8081,
} as const;

export const API_CONFIG = {
  baseUrl: `http://${NODES_CONFIG.backendIp}:${NODES_CONFIG.backendPort}/api`,
  angularFrontUrl: `http://${NODES_CONFIG.angularFrontIp}:${NODES_CONFIG.angularFrontPort}`,
  javaFrontUrl: `http://${NODES_CONFIG.javaFrontIp}:${NODES_CONFIG.javaFrontPort}`,
} as const;