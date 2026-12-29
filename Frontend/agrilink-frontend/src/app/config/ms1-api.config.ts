export const MS1_API_CONFIG = {
  gatewayBaseUrl: '',
  usersBaseUrl: '/api/ms1/users',
  keycloak: {
    baseUrl: '/realms',
    realm: 'agrilink',
    clientId: 'agrilink-frontend',
    tokenUrl: '/realms/agrilink/protocol/openid-connect/token',
  },
};
