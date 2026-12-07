"""관리자 API 접근 허용 대역 검사."""
import ipaddress
import logging

logger = logging.getLogger(__name__)


class IpAllowList:
    """CIDR 목록에 포함된 주소만 허용한다."""

    def __init__(self, cidrs):
        """CIDR 문자열 목록을 네트워크 객체로 바꿔 둔다."""
        self.networks = [ipaddress.ip_network(c, strict=False) for c in cidrs]

    def allows(self, address):
        """주소가 허용 대역에 속하는지 확인한다. 형식이 잘못되면 거부한다."""
        allowed = False
        try:
            ip = ipaddress.ip_address(address)
            allowed = any(ip in net for net in self.networks)
        # [GoodCode][BLK-09][EXC-05] 잘못된 주소 형식을 기록함
        except ValueError:
            logger.warning("IP 주소 형식이 올바르지 않음 %s", address)
        return allowed

    def describe(self):
        """설정된 대역을 문자열 목록으로 돌려준다."""
        return [str(net) for net in self.networks]
